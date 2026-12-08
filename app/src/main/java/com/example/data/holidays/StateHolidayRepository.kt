package com.example.data.holidays

import android.content.Context
import com.example.localization.IndianLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

data class StateHolidayFetchState(
    val isFetching: Boolean = false,
    val activeState: IndianState = IndianState.ALL_INDIA,
    val activeYear: Int = 2026,
    val fetchedCount: Int = 0,
    val lastUpdatedEpochMs: Long = 0L,
    val statusMessage: String = "Curated regional catalog active",
    val errorMessage: String? = null,
    val fetchedByBucket: Map<String, List<HolidayRecord>> = emptyMap()
) {
    fun holidaysFor(state: IndianState, year: Int): List<HolidayRecord> =
        fetchedByBucket[bucketKey(state, year)].orEmpty()

    companion object {
        fun bucketKey(state: IndianState, year: Int): String = "${state.code.uppercase()}_$year"
    }
}

/**
 * Caches and fetches regional & religious holidays per Indian state/UT and year in SharedPreferences
 * so fetched state calendars remain available offline across launches.
 */
class StateHolidayRepository(
    context: Context,
    private val fetcherService: StateHolidayFetcherService = StateHolidayFetcherService()
) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val fetchedTimestampByBucket = mutableMapOf<String, Long>()
    private val _stateFlow = MutableStateFlow(loadInitialState())
    val stateFlow: StateFlow<StateHolidayFetchState> = _stateFlow.asStateFlow()

    private fun loadInitialState(): StateHolidayFetchState {
        val raw = prefs.getString(KEY_CACHE_JSON, null)
        val buckets = mutableMapOf<String, List<HolidayRecord>>()
        if (!raw.isNullOrBlank()) {
            runCatching {
                val root = JSONObject(raw)
                val keys = root.keys()
                while (keys.hasNext()) {
                    val bucket = keys.next()
                    val obj = root.optJSONObject(bucket) ?: continue
                    val updatedAt = obj.optLong("updatedAt", 0L)
                    val arr = obj.optJSONArray("holidays") ?: continue
                    val list = decodeRecords(arr)
                    if (list.isNotEmpty()) {
                        buckets[bucket] = list
                        fetchedTimestampByBucket[bucket] = updatedAt
                    }
                }
            }
        }
        return StateHolidayFetchState(fetchedByBucket = buckets)
    }

    suspend fun fetchOrRefresh(
        state: IndianState,
        year: Int,
        language: IndianLanguage,
        force: Boolean = false
    ): Result<List<HolidayRecord>> {
        val bucket = StateHolidayFetchState.bucketKey(state, year)
        val existing = _stateFlow.value.fetchedByBucket[bucket].orEmpty()
        val lastUpdated = fetchedTimestampByBucket[bucket] ?: 0L
        val ageMs = System.currentTimeMillis() - lastUpdated

        if (!force && existing.isNotEmpty() && ageMs in 0L..CACHE_TTL_MS) {
            _stateFlow.value = _stateFlow.value.copy(
                isFetching = false,
                activeState = state,
                activeYear = year,
                fetchedCount = existing.size,
                lastUpdatedEpochMs = lastUpdated,
                statusMessage = "Cached ${existing.size} live ${state.displayName} holidays",
                errorMessage = null
            )
            return Result.success(existing)
        }

        _stateFlow.value = _stateFlow.value.copy(
            isFetching = true,
            activeState = state,
            activeYear = year,
            errorMessage = null,
            statusMessage = "Fetching ${state.displayName} regional & religious holidays ($year)…"
        )

        val result = fetcherService.fetchRegionalHolidays(
            state = state,
            year = year,
            language = language,
            isBackgroundAutoSync = !force
        )

        return result.fold(
            onSuccess = { fetchedList ->
                val nowMs = System.currentTimeMillis()
                fetchedTimestampByBucket[bucket] = nowMs
                val updatedMap = _stateFlow.value.fetchedByBucket.toMutableMap().apply {
                    put(bucket, fetchedList)
                }
                persistBuckets(updatedMap)
                _stateFlow.value = _stateFlow.value.copy(
                    isFetching = false,
                    activeState = state,
                    activeYear = year,
                    fetchedCount = fetchedList.size,
                    lastUpdatedEpochMs = nowMs,
                    statusMessage = "Synced ${fetchedList.size} ${state.displayName} regional & multi-faith holidays ($year)",
                    errorMessage = null,
                    fetchedByBucket = updatedMap
                )
                Result.success(fetchedList)
            },
            onFailure = { error ->
                val msg = if (force) {
                    error.localizedMessage?.takeIf { it.isNotBlank() }
                        ?: "Live fetch unavailable; curated ${state.displayName} calendar active."
                } else {
                    null
                }
                _stateFlow.value = _stateFlow.value.copy(
                    isFetching = false,
                    activeState = state,
                    activeYear = year,
                    fetchedCount = existing.size,
                    lastUpdatedEpochMs = lastUpdated,
                    statusMessage = "Curated ${state.displayName} catalog active",
                    errorMessage = msg
                )
                Result.failure(error)
            }
        )
    }

    private fun persistBuckets(buckets: Map<String, List<HolidayRecord>>) {
        val root = JSONObject()
        buckets.forEach { (bucket, records) ->
            val obj = JSONObject()
            obj.put("updatedAt", fetchedTimestampByBucket[bucket] ?: System.currentTimeMillis())
            obj.put("holidays", encodeRecords(records))
            root.put(bucket, obj)
        }
        prefs.edit().putString(KEY_CACHE_JSON, root.toString()).apply()
    }

    private fun encodeRecords(records: List<HolidayRecord>): JSONArray {
        val arr = JSONArray()
        records.forEach { rec ->
            val obj = JSONObject()
            obj.put("id", rec.id)
            obj.put("year", rec.year)
            obj.put("month", rec.month)
            obj.put("day", rec.day)
            obj.put("defaultName", rec.defaultName)
            obj.put("tradition", rec.tradition)
            obj.put("description", rec.description)
            obj.put("gazetted", rec.gazetted)
            obj.put("religion", rec.religion.name)
            obj.put("significance", rec.significance.name)
            obj.put("states", JSONArray(rec.states.map { it.code }))
            val locObj = JSONObject()
            rec.localizedNames.forEach { (k, v) -> locObj.put(k, v) }
            obj.put("localizedNames", locObj)
            arr.put(obj)
        }
        return arr
    }

    private fun decodeRecords(array: JSONArray): List<HolidayRecord> {
        val out = mutableListOf<HolidayRecord>()
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val id = obj.optString("id").trim()
            val defaultName = obj.optString("defaultName").trim()
            val year = obj.optInt("year", -1)
            val month = obj.optInt("month", -1)
            val day = obj.optInt("day", -1)
            if (id.isBlank() || defaultName.isBlank() || year < 2020 || month !in 1..12 || day !in 1..31) {
                continue
            }
            val statesArr = obj.optJSONArray("states")
            val stateSet = buildSet {
                if (statesArr != null) {
                    for (j in 0 until statesArr.length()) {
                        add(IndianState.fromCode(statesArr.optString(j)))
                    }
                }
                if (isEmpty()) add(IndianState.ALL_INDIA)
            }
            val locObj = obj.optJSONObject("localizedNames")
            val localizedNames = buildMap {
                if (locObj != null) {
                    val keys = locObj.keys()
                    while (keys.hasNext()) {
                        val k = keys.next()
                        val v = locObj.optString(k)
                        if (v.isNotBlank()) put(k, v)
                    }
                }
            }
            val religion = runCatching {
                HolidayReligion.valueOf(obj.optString("religion"))
            }.getOrElse {
                HolidayReligion.fromRaw(obj.optString("religion"), obj.optString("tradition"), defaultName)
            }
            val significance = runCatching {
                CulturalSignificance.valueOf(obj.optString("significance"))
            }.getOrElse { CulturalSignificance.REGIONAL_STATE }

            out.add(
                HolidayRecord(
                    id = id,
                    year = year,
                    month = month,
                    day = day,
                    defaultName = defaultName,
                    localizedNames = localizedNames,
                    states = stateSet,
                    significance = significance,
                    tradition = obj.optString("tradition").ifBlank { "Regional Observance" },
                    description = obj.optString("description"),
                    gazetted = obj.optBoolean("gazetted", false),
                    religion = religion,
                    isLiveFetched = true
                )
            )
        }
        return out
    }

    companion object {
        private const val PREFS_NAME = "bharat_state_holidays_cache"
        private const val KEY_CACHE_JSON = "cached_state_holidays_v1"
        private const val CACHE_TTL_MS = 7L * 24L * 60L * 60L * 1000L
    }
}
