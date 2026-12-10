package com.example.data.holidays

import android.content.Context
import com.example.localization.IndianLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

data class CommunityCalendarCacheEntry(
    val community: IndianCommunity,
    val state: IndianState,
    val year: Int,
    val languageCode: String,
    val summary: String,
    val holidays: List<HolidayRecord>,
    val auspiciousDates: List<CommunityAuspiciousDate>,
    val fetchedAtEpochMs: Long
)

data class CommunityCalendarFetchState(
    val activeCommunity: IndianCommunity = IndianCommunity.ALL_COMMUNITIES,
    val activeState: IndianState = IndianState.ALL_INDIA,
    val activeYear: Int = 2026,
    val isFetching: Boolean = false,
    val statusMessage: String = "Curated multi-community calendar active",
    val errorMessage: String? = null,
    val lastUpdatedEpochMs: Long = 0L,
    val entriesByCacheKey: Map<String, CommunityCalendarCacheEntry> = emptyMap()
) {
    fun entryFor(
        community: IndianCommunity,
        state: IndianState,
        year: Int,
        languageCode: String
    ): CommunityCalendarCacheEntry? =
        entriesByCacheKey[cacheKey(community, state, year, languageCode)]
            ?: entriesByCacheKey.values.firstOrNull {
                it.community == community && it.state == state && it.year == year
            }

    companion object {
        fun cacheKey(
            community: IndianCommunity,
            state: IndianState,
            year: Int,
            languageCode: String
        ): String = "${community.id}_${state.code}_${year}_${languageCode.lowercase()}"
    }
}

/**
 * Caches and fetches community-specific holidays (national, regional, religious) and
 * auspicious dates across India via Firebase AI Logic with persistent local SharedPreferences cache.
 */
class CommunityCalendarRepository(
    context: Context,
    private val fetcherService: CommunityCalendarFetcherService = CommunityCalendarFetcherService()
) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val _stateFlow = MutableStateFlow(loadInitialState())
    val stateFlow: StateFlow<CommunityCalendarFetchState> = _stateFlow.asStateFlow()

    private fun loadInitialState(): CommunityCalendarFetchState {
        val raw = prefs.getString(KEY_CACHE_JSON, null)
        val entries = if (!raw.isNullOrBlank()) deserializeCache(raw) else emptyMap()
        val latest = entries.values.maxByOrNull { it.fetchedAtEpochMs }
        val savedCommunity = IndianCommunity.fromId(prefs.getString(KEY_SELECTED_COMMUNITY, null))
        return CommunityCalendarFetchState(
            activeCommunity = savedCommunity,
            activeState = latest?.state ?: IndianState.ALL_INDIA,
            activeYear = latest?.year ?: 2026,
            isFetching = false,
            statusMessage = latest?.summary?.ifBlank {
                "Loaded live-synced ${latest.community.shortLabel} calendar (${latest.state.displayName})"
            } ?: "Curated national, regional, religious & auspicious calendar ready",
            lastUpdatedEpochMs = latest?.fetchedAtEpochMs ?: 0L,
            entriesByCacheKey = entries
        )
    }

    fun readSelectedCommunity(): IndianCommunity = _stateFlow.value.activeCommunity

    fun selectCommunity(community: IndianCommunity) {
        prefs.edit().putString(KEY_SELECTED_COMMUNITY, community.id).apply()
        val existing = _stateFlow.value
        _stateFlow.value = existing.copy(
            activeCommunity = community,
            errorMessage = null
        )
    }

    fun isCacheFresh(
        community: IndianCommunity,
        state: IndianState,
        year: Int,
        languageCode: String,
        maxAgeMs: Long = DEFAULT_CACHE_TTL_MS
    ): Boolean {
        val entry = _stateFlow.value.entryFor(community, state, year, languageCode) ?: return false
        return (System.currentTimeMillis() - entry.fetchedAtEpochMs) < maxAgeMs
    }

    suspend fun fetchOrRefresh(
        community: IndianCommunity,
        state: IndianState,
        year: Int,
        language: IndianLanguage,
        force: Boolean = false
    ): Result<CommunityFetchPayload> {
        val key = CommunityCalendarFetchState.cacheKey(community, state, year, language.code)
        val cached = _stateFlow.value.entriesByCacheKey[key]
        if (!force && cached != null && isCacheFresh(community, state, year, language.code)) {
            _stateFlow.value = _stateFlow.value.copy(
                activeCommunity = community,
                activeState = state,
                activeYear = year,
                statusMessage = cached.summary.ifBlank {
                    "Synced ${community.shortLabel} · ${state.displayName} ($year)"
                },
                errorMessage = null,
                lastUpdatedEpochMs = cached.fetchedAtEpochMs
            )
            return Result.success(
                CommunityFetchPayload(
                    summary = cached.summary,
                    holidays = cached.holidays,
                    auspiciousDates = cached.auspiciousDates
                )
            )
        }

        _stateFlow.value = _stateFlow.value.copy(
            activeCommunity = community,
            activeState = state,
            activeYear = year,
            isFetching = true,
            errorMessage = null,
            statusMessage = "Fetching ${community.displayName} holidays & auspicious dates for ${state.displayName} ($year)…"
        )

        val res = fetcherService.fetchCommunityCalendar(
            community = community,
            state = state,
            year = year,
            language = language
        )
        res.fold(
            onSuccess = { payload ->
                val now = System.currentTimeMillis()
                val newEntry = CommunityCalendarCacheEntry(
                    community = community,
                    state = state,
                    year = year,
                    languageCode = language.code,
                    summary = payload.summary,
                    holidays = payload.holidays,
                    auspiciousDates = payload.auspiciousDates,
                    fetchedAtEpochMs = now
                )
                val updatedMap = _stateFlow.value.entriesByCacheKey.toMutableMap().apply {
                    put(key, newEntry)
                }
                persistCache(updatedMap)
                _stateFlow.value = _stateFlow.value.copy(
                    activeCommunity = community,
                    activeState = state,
                    activeYear = year,
                    isFetching = false,
                    statusMessage = payload.summary.ifBlank {
                        "Fetched ${payload.holidays.size} holidays & ${payload.auspiciousDates.size} auspicious dates for ${community.shortLabel}"
                    },
                    errorMessage = null,
                    lastUpdatedEpochMs = now,
                    entriesByCacheKey = updatedMap
                )
            },
            onFailure = { err ->
                val errMsg = err.localizedMessage?.takeIf { it.isNotBlank() }
                    ?: "Live fetch unavailable; showing curated ${community.shortLabel} calendar."
                _stateFlow.value = _stateFlow.value.copy(
                    activeCommunity = community,
                    activeState = state,
                    activeYear = year,
                    isFetching = false,
                    statusMessage = "Showing curated ${community.displayName} calendar",
                    errorMessage = errMsg
                )
            }
        )
        return res
    }

    private fun persistCache(map: Map<String, CommunityCalendarCacheEntry>) {
        // Keep up to 16 recent community+state+year cache entries
        val trimmed = map.entries
            .sortedByDescending { it.value.fetchedAtEpochMs }
            .take(16)
        val root = JSONObject()
        trimmed.forEach { (key, entry) ->
            val hArr = JSONArray()
            entry.holidays.forEach { h ->
                hArr.put(JSONObject().apply {
                    put("id", h.id)
                    put("year", h.year)
                    put("month", h.month)
                    put("day", h.day)
                    put("defaultName", h.defaultName)
                    put("localizedNames", JSONObject(h.localizedNames))
                    put("isPanIndia", h.isPanIndia())
                    put("significance", h.significance.name)
                    put("tradition", h.tradition)
                    put("description", h.description)
                    put("gazetted", h.gazetted)
                    put("religion", h.religion.name)
                })
            }
            val aArr = JSONArray()
            entry.auspiciousDates.forEach { a ->
                aArr.put(JSONObject().apply {
                    put("id", a.id)
                    put("year", a.year)
                    put("month", a.month)
                    put("day", a.day)
                    put("defaultName", a.defaultName)
                    put("localizedName", a.localizedName)
                    put("sacredTiming", a.sacredTiming)
                    put("auspiciousFor", a.auspiciousFor)
                    put("traditionNote", a.traditionNote)
                    put("isMajorSacredDay", a.isMajorSacredDay)
                })
            }
            root.put(key, JSONObject().apply {
                put("community", entry.community.id)
                put("state", entry.state.code)
                put("year", entry.year)
                put("languageCode", entry.languageCode)
                put("summary", entry.summary)
                put("fetchedAtEpochMs", entry.fetchedAtEpochMs)
                put("holidays", hArr)
                put("auspiciousDates", aArr)
            })
        }
        prefs.edit().putString(KEY_CACHE_JSON, root.toString()).apply()
    }

    private fun deserializeCache(raw: String): Map<String, CommunityCalendarCacheEntry> {
        val result = linkedMapOf<String, CommunityCalendarCacheEntry>()
        val root = runCatching { JSONObject(raw) }.getOrNull() ?: return result
        val keys = root.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            val obj = root.optJSONObject(key) ?: continue
            val community = IndianCommunity.fromId(obj.optString("community"))
            val state = IndianState.fromCode(obj.optString("state"))
            val year = obj.optInt("year", 2026)
            val langCode = obj.optString("languageCode", "en")
            val summary = obj.optString("summary", "")
            val fetchedAt = obj.optLong("fetchedAtEpochMs", 0L)

            val hArr = obj.optJSONArray("holidays") ?: JSONArray()
            val holidays = mutableListOf<HolidayRecord>()
            for (i in 0 until hArr.length()) {
                val item = hArr.optJSONObject(i) ?: continue
                val locMap = mutableMapOf<String, String>()
                val locObj = item.optJSONObject("localizedNames")
                if (locObj != null) {
                    val lKeys = locObj.keys()
                    while (lKeys.hasNext()) {
                        val lk = lKeys.next()
                        locMap[lk] = locObj.optString(lk)
                    }
                }
                val isPanIndia = item.optBoolean("isPanIndia", false)
                val sig = runCatching {
                    CulturalSignificance.valueOf(item.optString("significance"))
                }.getOrDefault(CulturalSignificance.REGIONAL_STATE)
                val rel = runCatching {
                    HolidayReligion.valueOf(item.optString("religion"))
                }.getOrDefault(HolidayReligion.CIVIC_CULTURAL)
                holidays += HolidayRecord(
                    id = item.optString("id"),
                    year = item.optInt("year", year),
                    month = item.optInt("month", 1),
                    day = item.optInt("day", 1),
                    defaultName = item.optString("defaultName"),
                    localizedNames = locMap,
                    states = if (isPanIndia) setOf(IndianState.ALL_INDIA) else setOf(state),
                    significance = sig,
                    tradition = item.optString("tradition"),
                    description = item.optString("description"),
                    gazetted = item.optBoolean("gazetted", false),
                    religion = rel,
                    isLiveFetched = true
                )
            }

            val aArr = obj.optJSONArray("auspiciousDates") ?: JSONArray()
            val auspicious = mutableListOf<CommunityAuspiciousDate>()
            for (i in 0 until aArr.length()) {
                val item = aArr.optJSONObject(i) ?: continue
                auspicious += CommunityAuspiciousDate(
                    id = item.optString("id"),
                    year = item.optInt("year", year),
                    month = item.optInt("month", 1),
                    day = item.optInt("day", 1),
                    community = community,
                    defaultName = item.optString("defaultName"),
                    localizedName = item.optString("localizedName"),
                    sacredTiming = item.optString("sacredTiming"),
                    auspiciousFor = item.optString("auspiciousFor"),
                    traditionNote = item.optString("traditionNote"),
                    isMajorSacredDay = item.optBoolean("isMajorSacredDay", true),
                    isLiveFetched = true
                )
            }

            result[key] = CommunityCalendarCacheEntry(
                community = community,
                state = state,
                year = year,
                languageCode = langCode,
                summary = summary,
                holidays = holidays,
                auspiciousDates = auspicious,
                fetchedAtEpochMs = fetchedAt
            )
        }
        return result
    }

    private companion object {
        const val PREFS_NAME = "bharat_community_calendar_cache"
        const val KEY_CACHE_JSON = "community_cache_entries"
        const val KEY_SELECTED_COMMUNITY = "selected_indian_community"
        const val DEFAULT_CACHE_TTL_MS = 7L * 24L * 60L * 60L * 1000L
    }
}
