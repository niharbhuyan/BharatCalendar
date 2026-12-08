package com.example.data.holidays

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

/**
 * Curated visibility presets so users can switch festival visibility with one tap
 * or customize individual religions, scopes, and festivals.
 */
enum class VisibilityPreset(val label: String, val subtitle: String) {
    ALL_TRADITIONS("All Traditions", "Every regional, national & multi-faith festival"),
    STATE_REGIONAL_ONLY("State Regional", "Regional state festivals + civic days only"),
    HINDU_CIVIC("Hindu & Civic", "Hindu festivals, harvest & national days"),
    ISLAMIC_CIVIC("Islamic & Civic", "Islamic observances & national days"),
    SIKH_CIVIC("Sikh & Civic", "Gurpurabs, Sikh observances & national days"),
    CHRISTIAN_CIVIC("Christian & Civic", "Christian observances & national days"),
    BUDDHIST_JAIN_CIVIC("Buddhist, Jain & Civic", "Buddhist, Jain & civic observances"),
    GAZETTED_ONLY("Gazetted Holidays", "Official public gazetted holidays only")
}

/**
 * Persisted user visibility rules governing which regional, religious, and individual
 * festivals appear across the Calendar grid, Festival Directory, and upcoming alerts.
 */
data class HolidayVisibilityPreferences(
    val showPanIndiaHolidays: Boolean = true,
    val showRegionalStateHolidays: Boolean = true,
    val gazettedOnly: Boolean = false,
    val visibleReligions: Set<HolidayReligion> = HolidayReligion.entries.toSet(),
    val visibleSignificances: Set<CulturalSignificance> = CulturalSignificance.entries.toSet(),
    val hiddenHolidayKeys: Set<String> = emptySet(),
    val pinnedHolidayKeys: Set<String> = emptySet()
) {
    fun isCustomized(): Boolean =
        !showPanIndiaHolidays ||
            !showRegionalStateHolidays ||
            gazettedOnly ||
            visibleReligions.size != HolidayReligion.entries.size ||
            visibleSignificances.size != CulturalSignificance.entries.size ||
            hiddenHolidayKeys.isNotEmpty()
}

/**
 * Pure filtering and preset engine for regional and religious festival visibility.
 */
object HolidayVisibilityEngine {

    fun isHolidayVisible(
        holiday: HolidayRecord,
        activeState: IndianState,
        prefs: HolidayVisibilityPreferences
    ): Boolean {
        if (!holiday.isApplicableTo(activeState)) return false

        val prefKey = holiday.canonicalPreferenceKey()
        if (prefKey in prefs.hiddenHolidayKeys) return false

        val isPanIndia = holiday.isPanIndia()
        if (isPanIndia && !prefs.showPanIndiaHolidays) return false
        if (!isPanIndia && !prefs.showRegionalStateHolidays) return false

        if (prefs.gazettedOnly && !holiday.gazetted) return false
        if (holiday.religion !in prefs.visibleReligions) return false
        if (holiday.significance !in prefs.visibleSignificances) return false

        return true
    }

    fun filterVisibleHolidays(
        holidays: List<HolidayRecord>,
        activeState: IndianState,
        prefs: HolidayVisibilityPreferences,
        significanceFilter: CulturalSignificance? = null,
        searchQuery: String = "",
        languageCode: String = "en"
    ): List<HolidayRecord> {
        val q = searchQuery.trim().lowercase()
        return holidays.filter { holiday ->
            isHolidayVisible(holiday, activeState, prefs) &&
                (significanceFilter == null || holiday.significance == significanceFilter) &&
                (q.isEmpty() ||
                    holiday.defaultName.lowercase().contains(q) ||
                    holiday.localizedTitle(languageCode).lowercase().contains(q) ||
                    holiday.tradition.lowercase().contains(q) ||
                    holiday.description.lowercase().contains(q) ||
                    holiday.religion.displayName.lowercase().contains(q) ||
                    holiday.states.any { it.displayName.lowercase().contains(q) })
        }.sortedWith(
            compareByDescending<HolidayRecord> { it.canonicalPreferenceKey() in prefs.pinnedHolidayKeys }
                .thenBy { it.year }
                .thenBy { it.month }
                .thenBy { it.day }
                .thenBy { it.defaultName }
        )
    }

    fun countHiddenByPreferences(
        allHolidaysForStateAndYear: List<HolidayRecord>,
        activeState: IndianState,
        prefs: HolidayVisibilityPreferences
    ): Int = allHolidaysForStateAndYear.count { holiday ->
        holiday.isApplicableTo(activeState) && !isHolidayVisible(holiday, activeState, prefs)
    }

    fun applyPreset(
        current: HolidayVisibilityPreferences,
        preset: VisibilityPreset
    ): HolidayVisibilityPreferences = when (preset) {
        VisibilityPreset.ALL_TRADITIONS -> current.copy(
            showPanIndiaHolidays = true,
            showRegionalStateHolidays = true,
            gazettedOnly = false,
            visibleReligions = HolidayReligion.entries.toSet(),
            visibleSignificances = CulturalSignificance.entries.toSet(),
            hiddenHolidayKeys = emptySet()
        )
        VisibilityPreset.STATE_REGIONAL_ONLY -> current.copy(
            showPanIndiaHolidays = false,
            showRegionalStateHolidays = true,
            gazettedOnly = false,
            visibleReligions = HolidayReligion.entries.toSet(),
            visibleSignificances = CulturalSignificance.entries.toSet()
        )
        VisibilityPreset.HINDU_CIVIC -> current.copy(
            showPanIndiaHolidays = true,
            showRegionalStateHolidays = true,
            gazettedOnly = false,
            visibleReligions = setOf(HolidayReligion.HINDU, HolidayReligion.CIVIC_CULTURAL)
        )
        VisibilityPreset.ISLAMIC_CIVIC -> current.copy(
            showPanIndiaHolidays = true,
            showRegionalStateHolidays = true,
            gazettedOnly = false,
            visibleReligions = setOf(HolidayReligion.ISLAMIC, HolidayReligion.CIVIC_CULTURAL)
        )
        VisibilityPreset.SIKH_CIVIC -> current.copy(
            showPanIndiaHolidays = true,
            showRegionalStateHolidays = true,
            gazettedOnly = false,
            visibleReligions = setOf(HolidayReligion.SIKH, HolidayReligion.CIVIC_CULTURAL)
        )
        VisibilityPreset.CHRISTIAN_CIVIC -> current.copy(
            showPanIndiaHolidays = true,
            showRegionalStateHolidays = true,
            gazettedOnly = false,
            visibleReligions = setOf(HolidayReligion.CHRISTIAN, HolidayReligion.CIVIC_CULTURAL)
        )
        VisibilityPreset.BUDDHIST_JAIN_CIVIC -> current.copy(
            showPanIndiaHolidays = true,
            showRegionalStateHolidays = true,
            gazettedOnly = false,
            visibleReligions = setOf(
                HolidayReligion.BUDDHIST,
                HolidayReligion.JAIN,
                HolidayReligion.CIVIC_CULTURAL
            )
        )
        VisibilityPreset.GAZETTED_ONLY -> current.copy(
            showPanIndiaHolidays = true,
            showRegionalStateHolidays = true,
            gazettedOnly = true,
            visibleReligions = HolidayReligion.entries.toSet(),
            visibleSignificances = CulturalSignificance.entries.toSet()
        )
    }
}

/**
 * SharedPreferences-backed persistence store for [HolidayVisibilityPreferences].
 */
class HolidayVisibilityStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val _stateFlow = MutableStateFlow(loadPreferences())
    val stateFlow: StateFlow<HolidayVisibilityPreferences> = _stateFlow.asStateFlow()

    private fun loadPreferences(): HolidayVisibilityPreferences {
        val raw = prefs.getString(KEY_PREFS_JSON, null)
        if (raw.isNullOrBlank()) return HolidayVisibilityPreferences()
        return runCatching {
            val obj = JSONObject(raw)
            val religionsArr = obj.optJSONArray("visibleReligions")
            val religions = if (religionsArr != null) {
                buildSet {
                    for (i in 0 until religionsArr.length()) {
                        runCatching { HolidayReligion.valueOf(religionsArr.optString(i)) }
                            .getOrNull()
                            ?.let(::add)
                    }
                }
            } else {
                HolidayReligion.entries.toSet()
            }

            val sigArr = obj.optJSONArray("visibleSignificances")
            val significances = if (sigArr != null) {
                buildSet {
                    for (i in 0 until sigArr.length()) {
                        runCatching { CulturalSignificance.valueOf(sigArr.optString(i)) }
                            .getOrNull()
                            ?.let(::add)
                    }
                }
            } else {
                CulturalSignificance.entries.toSet()
            }

            val hiddenArr = obj.optJSONArray("hiddenHolidayKeys")
            val hidden = buildSet {
                if (hiddenArr != null) {
                    for (i in 0 until hiddenArr.length()) {
                        hiddenArr.optString(i).takeIf { it.isNotBlank() }?.let(::add)
                    }
                }
            }

            val pinnedArr = obj.optJSONArray("pinnedHolidayKeys")
            val pinned = buildSet {
                if (pinnedArr != null) {
                    for (i in 0 until pinnedArr.length()) {
                        pinnedArr.optString(i).takeIf { it.isNotBlank() }?.let(::add)
                    }
                }
            }

            HolidayVisibilityPreferences(
                showPanIndiaHolidays = obj.optBoolean("showPanIndiaHolidays", true),
                showRegionalStateHolidays = obj.optBoolean("showRegionalStateHolidays", true),
                gazettedOnly = obj.optBoolean("gazettedOnly", false),
                visibleReligions = religions,
                visibleSignificances = significances,
                hiddenHolidayKeys = hidden,
                pinnedHolidayKeys = pinned
            )
        }.getOrElse { HolidayVisibilityPreferences() }
    }

    private fun update(transform: (HolidayVisibilityPreferences) -> HolidayVisibilityPreferences) {
        val updated = transform(_stateFlow.value)
        _stateFlow.value = updated
        savePreferences(updated)
    }

    private fun savePreferences(value: HolidayVisibilityPreferences) {
        val obj = JSONObject().apply {
            put("showPanIndiaHolidays", value.showPanIndiaHolidays)
            put("showRegionalStateHolidays", value.showRegionalStateHolidays)
            put("gazettedOnly", value.gazettedOnly)
            put("visibleReligions", JSONArray(value.visibleReligions.map { it.name }))
            put("visibleSignificances", JSONArray(value.visibleSignificances.map { it.name }))
            put("hiddenHolidayKeys", JSONArray(value.hiddenHolidayKeys.toList()))
            put("pinnedHolidayKeys", JSONArray(value.pinnedHolidayKeys.toList()))
        }
        prefs.edit().putString(KEY_PREFS_JSON, obj.toString()).apply()
    }

    fun setShowPanIndia(enabled: Boolean) = update {
        it.copy(showPanIndiaHolidays = enabled)
    }

    fun setShowRegionalState(enabled: Boolean) = update {
        it.copy(showRegionalStateHolidays = enabled)
    }

    fun setGazettedOnly(enabled: Boolean) = update {
        it.copy(gazettedOnly = enabled)
    }

    fun toggleReligion(religion: HolidayReligion) = update { current ->
        val next = current.visibleReligions.toMutableSet()
        if (religion in next) next.remove(religion) else next.add(religion)
        current.copy(visibleReligions = next)
    }

    fun toggleSignificance(significance: CulturalSignificance) = update { current ->
        val next = current.visibleSignificances.toMutableSet()
        if (significance in next) next.remove(significance) else next.add(significance)
        current.copy(visibleSignificances = next)
    }

    fun toggleIndividualHolidayHidden(holiday: HolidayRecord) = update { current ->
        val key = holiday.canonicalPreferenceKey()
        val next = current.hiddenHolidayKeys.toMutableSet()
        if (key in next) next.remove(key) else next.add(key)
        current.copy(hiddenHolidayKeys = next)
    }

    fun setIndividualHolidayVisible(holiday: HolidayRecord, visible: Boolean) = update { current ->
        val key = holiday.canonicalPreferenceKey()
        val next = current.hiddenHolidayKeys.toMutableSet()
        if (visible) next.remove(key) else next.add(key)
        current.copy(hiddenHolidayKeys = next)
    }

    fun togglePinHoliday(holiday: HolidayRecord) = update { current ->
        val key = holiday.canonicalPreferenceKey()
        val next = current.pinnedHolidayKeys.toMutableSet()
        if (key in next) next.remove(key) else next.add(key)
        current.copy(pinnedHolidayKeys = next)
    }

    fun applyPreset(preset: VisibilityPreset) = update { current ->
        HolidayVisibilityEngine.applyPreset(current, preset)
    }

    fun restoreAllHiddenFestivals() = update { current ->
        current.copy(hiddenHolidayKeys = emptySet())
    }

    fun resetDefaults() = update {
        HolidayVisibilityPreferences()
    }

    companion object {
        private const val PREFS_NAME = "bharat_holiday_visibility_prefs"
        private const val KEY_PREFS_JSON = "holiday_visibility_prefs_v1"
    }
}
