package com.example.data.local

import android.content.Context
import com.example.data.firebase.CalendarEvent
import com.example.data.firebase.EventCategory
import com.example.data.holidays.HolidayReligion
import com.example.data.panchang.BudgetItemCategory
import com.example.data.panchang.BudgetLineItem
import com.example.data.panchang.FestivalBudgetRsvpEngine
import com.example.data.panchang.FestivalPlanProject
import com.example.data.panchang.GuestDietaryPref
import com.example.data.panchang.GuestRsvpEntry
import com.example.data.panchang.JapamalaState
import com.example.data.panchang.LunarAnniversaryRecord
import com.example.data.panchang.LunarAnniversaryType
import com.example.data.panchang.MuhuratCeremony
import com.example.data.panchang.QuizLearningProgress
import com.example.data.panchang.RsvpStatus
import com.example.data.panchang.SankalpProfile
import com.example.data.panchang.SavedKundliMatchRecord
import com.example.data.panchang.SavedKundliMatchSerializer
import com.example.localization.I18nLocaleManager
import com.example.notifications.AuspiciousPushWindow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar
import java.util.UUID

data class SavedLocationAnchor(
    val latitude: Double,
    val longitude: Double,
    val locality: String?
)

/**
 * Device-local store supporting full Guest / unauthenticated usage of Bharat Calendar
 * without any Firestore access until the user optionally chooses to sign in with Google.
 */
class GuestCalendarStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _eventsFlow = MutableStateFlow(loadEventsFromPrefs())
    val eventsFlow: StateFlow<List<CalendarEvent>> = _eventsFlow.asStateFlow()

    private val _lunarAnniversariesFlow = MutableStateFlow(loadLunarAnniversariesFromPrefs())
    val lunarAnniversariesFlow: StateFlow<List<LunarAnniversaryRecord>> = _lunarAnniversariesFlow.asStateFlow()

    private val _sankalpProfileFlow = MutableStateFlow(loadSankalpProfileFromPrefs())
    val sankalpProfileFlow: StateFlow<SankalpProfile> = _sankalpProfileFlow.asStateFlow()

    private val _japamalaStateFlow = MutableStateFlow(loadJapamalaStateFromPrefs())
    val japamalaStateFlow: StateFlow<JapamalaState> = _japamalaStateFlow.asStateFlow()

    private val _savedKundliMatchesFlow = MutableStateFlow(loadSavedKundliMatchesFromPrefs())
    val savedKundliMatchesFlow: StateFlow<List<SavedKundliMatchRecord>> = _savedKundliMatchesFlow.asStateFlow()

    private val _panchakBhadraAlertsEnabledFlow = MutableStateFlow(getPanchakBhadraAlertsEnabled())
    val panchakBhadraAlertsEnabledFlow: StateFlow<Boolean> = _panchakBhadraAlertsEnabledFlow.asStateFlow()

    private val _checkedTarpanStepIdsFlow = MutableStateFlow(getCheckedTarpanStepIds())
    val checkedTarpanStepIdsFlow: StateFlow<Set<String>> = _checkedTarpanStepIdsFlow.asStateFlow()

    private val _festivalPlanProjectsFlow = MutableStateFlow(loadFestivalPlanProjectsFromPrefs())
    val festivalPlanProjectsFlow: StateFlow<List<FestivalPlanProject>> = _festivalPlanProjectsFlow.asStateFlow()

    private val _quizProgressFlow = MutableStateFlow(loadQuizProgressFromPrefs())
    val quizProgressFlow: StateFlow<QuizLearningProgress> = _quizProgressFlow.asStateFlow()

    fun hasSelectedLanguage(): Boolean = prefs.getBoolean(KEY_HAS_SELECTED_LANGUAGE, false)

    fun getFollowSystemLanguage(): Boolean = prefs.getBoolean(KEY_FOLLOW_SYSTEM_LANGUAGE, false)

    fun setFollowSystemLanguage(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_FOLLOW_SYSTEM_LANGUAGE, enabled).apply()
    }

    fun markLanguageSelected(languageCode: String) {
        val normalized = I18nLocaleManager.normalizeLanguageCode(languageCode)
        prefs.edit()
            .putString(KEY_LANGUAGE, normalized)
            .putBoolean(KEY_HAS_SELECTED_LANGUAGE, true)
            .putBoolean(KEY_FOLLOW_SYSTEM_LANGUAGE, false)
            .apply()
    }

    fun getLanguageCode(): String {
        if (getFollowSystemLanguage()) {
            return I18nLocaleManager.resolveSystemLanguageCode()
        }
        val stored = prefs.getString(KEY_LANGUAGE, null)
        if (!stored.isNullOrBlank()) {
            return I18nLocaleManager.normalizeLanguageCode(stored)
        }
        val detected = I18nLocaleManager.resolveSystemLanguageCode()
        return if (detected != "en") detected else "hi"
    }

    fun getStateCode(): String = prefs.getString(KEY_STATE, "ALL_INDIA") ?: "ALL_INDIA"

    fun getUseNativeNumerals(): Boolean = prefs.getBoolean(KEY_NATIVE_NUMERALS, true)

    fun saveSettings(languageCode: String, stateCode: String, useNativeNumerals: Boolean) {
        prefs.edit()
            .putString(KEY_LANGUAGE, I18nLocaleManager.normalizeLanguageCode(languageCode))
            .putString(KEY_STATE, stateCode)
            .putBoolean(KEY_NATIVE_NUMERALS, useNativeNumerals)
            .apply()
    }

    fun getUltraHd4kEnabled(): Boolean = prefs.getBoolean(KEY_ULTRA_HD_4K_ENABLED, true)

    fun setUltraHd4kEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_ULTRA_HD_4K_ENABLED, enabled).apply()
    }

    fun getUserRashiIndex(): Int = prefs.getInt(KEY_USER_RASHI_INDEX, 0).coerceIn(0, 11)

    fun getUserNakshatraIndex(): Int = prefs.getInt(KEY_USER_NAKSHATRA_INDEX, 0).coerceIn(0, 26)

    fun saveUserKundaliProfile(rashiIndex: Int, nakshatraIndex: Int) {
        prefs.edit()
            .putInt(KEY_USER_RASHI_INDEX, rashiIndex.coerceIn(0, 11))
            .putInt(KEY_USER_NAKSHATRA_INDEX, nakshatraIndex.coerceIn(0, 26))
            .apply()
    }

    fun getCheckedSamagriIds(): Set<String> =
        prefs.getStringSet(KEY_CHECKED_SAMAGRI_IDS, emptySet())?.toSet() ?: emptySet()

    fun toggleSamagriChecked(itemId: String): Set<String> {
        val current = getCheckedSamagriIds().toMutableSet()
        if (!current.add(itemId)) {
            current.remove(itemId)
        }
        prefs.edit().putStringSet(KEY_CHECKED_SAMAGRI_IDS, current).apply()
        return current
    }

    fun getFavoriteBabyNameIds(): Set<String> =
        prefs.getStringSet(KEY_FAVORITE_BABY_NAME_IDS, emptySet())?.toSet() ?: emptySet()

    fun toggleFavoriteBabyName(nameId: String): Set<String> {
        val current = getFavoriteBabyNameIds().toMutableSet()
        if (!current.add(nameId)) {
            current.remove(nameId)
        }
        prefs.edit().putStringSet(KEY_FAVORITE_BABY_NAME_IDS, current).apply()
        return current
    }

    fun getCheckedRecipeIngredientIds(): Set<String> =
        prefs.getStringSet(KEY_CHECKED_RECIPE_INGREDIENT_IDS, emptySet())?.toSet() ?: emptySet()

    fun toggleRecipeIngredientChecked(ingredientId: String): Set<String> {
        val current = getCheckedRecipeIngredientIds().toMutableSet()
        if (!current.add(ingredientId)) {
            current.remove(ingredientId)
        }
        prefs.edit().putStringSet(KEY_CHECKED_RECIPE_INGREDIENT_IDS, current).apply()
        return current
    }

    fun getNumerologyDob(): Triple<Int, Int, Int> {
        val year = prefs.getInt(KEY_NUMEROLOGY_DOB_YEAR, 1996).coerceIn(1920, 2035)
        val month = prefs.getInt(KEY_NUMEROLOGY_DOB_MONTH, 8).coerceIn(1, 12)
        val day = prefs.getInt(KEY_NUMEROLOGY_DOB_DAY, 15).coerceIn(1, 31)
        return Triple(year, month, day)
    }

    fun saveNumerologyDob(year: Int, month: Int, day: Int) {
        prefs.edit()
            .putInt(KEY_NUMEROLOGY_DOB_YEAR, year.coerceIn(1920, 2035))
            .putInt(KEY_NUMEROLOGY_DOB_MONTH, month.coerceIn(1, 12))
            .putInt(KEY_NUMEROLOGY_DOB_DAY, day.coerceIn(1, 31))
            .apply()
    }

    fun getSelectedPanjika(languageCode: String): String? =
        getAllSelectedPanjikas()[languageCode.lowercase()]

    fun getAllSelectedPanjikas(): Map<String, String> {
        val raw = prefs.getString(KEY_SELECTED_PANJIKAS_JSON, null) ?: return emptyMap()
        return try {
            val obj = JSONObject(raw)
            buildMap {
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val value = obj.optString(key)
                    if (key.isNotBlank() && value.isNotBlank()) {
                        put(key.lowercase(), value)
                    }
                }
            }
        } catch (_: Exception) {
            emptyMap()
        }
    }

    fun saveSelectedPanjika(languageCode: String, almanacIdOrName: String) {
        val updated = getAllSelectedPanjikas().toMutableMap()
        updated[languageCode.lowercase()] = almanacIdOrName
        val json = JSONObject()
        updated.forEach { (k, v) -> json.put(k, v) }
        prefs.edit().putString(KEY_SELECTED_PANJIKAS_JSON, json.toString()).apply()
    }

    fun getSavedLocationAnchor(): SavedLocationAnchor? {
        if (!prefs.contains(KEY_LATITUDE) || !prefs.contains(KEY_LONGITUDE)) return null
        val latBits = prefs.getLong(KEY_LATITUDE, 0L)
        val lonBits = prefs.getLong(KEY_LONGITUDE, 0L)
        val lat = java.lang.Double.longBitsToDouble(latBits)
        val lon = java.lang.Double.longBitsToDouble(lonBits)
        val locality = prefs.getString(KEY_LOCALITY, null)
        return SavedLocationAnchor(lat, lon, locality)
    }

    fun saveLocationAnchor(latitude: Double, longitude: Double, locality: String?) {
        prefs.edit()
            .putLong(KEY_LATITUDE, java.lang.Double.doubleToRawLongBits(latitude))
            .putLong(KEY_LONGITUDE, java.lang.Double.doubleToRawLongBits(longitude))
            .putString(KEY_LOCALITY, locality)
            .apply()
    }

    fun clearLocationAnchor() {
        prefs.edit()
            .remove(KEY_LATITUDE)
            .remove(KEY_LONGITUDE)
            .remove(KEY_LOCALITY)
            .apply()
    }

    fun getNotificationsEnabled(): Boolean = prefs.getBoolean(KEY_NOTIFICATIONS_ENABLED, true)

    fun getNotificationLeadDays(): Int = prefs.getInt(KEY_NOTIFICATION_LEAD_DAYS, 3).coerceIn(0, 14)

    fun getRegionalOnlyAlerts(): Boolean = prefs.getBoolean(KEY_REGIONAL_ONLY_ALERTS, false)

    fun saveNotificationPreferences(
        enabled: Boolean,
        leadDays: Int,
        regionalOnly: Boolean
    ) {
        prefs.edit()
            .putBoolean(KEY_NOTIFICATIONS_ENABLED, enabled)
            .putInt(KEY_NOTIFICATION_LEAD_DAYS, leadDays.coerceIn(0, 14))
            .putBoolean(KEY_REGIONAL_ONLY_ALERTS, regionalOnly)
            .apply()
    }

    fun getNotificationReligions(): Set<HolidayReligion> {
        val raw = prefs.getStringSet(KEY_NOTIFICATION_RELIGIONS, null)
            ?: return HolidayReligion.entries.toSet()
        return raw.mapNotNull { name ->
            runCatching { HolidayReligion.valueOf(name) }.getOrNull()
        }.toSet()
    }

    fun saveNotificationReligions(religions: Set<HolidayReligion>) {
        prefs.edit()
            .putStringSet(KEY_NOTIFICATION_RELIGIONS, religions.map { it.name }.toSet())
            .apply()
    }

    fun getNotificationHour(): Int = prefs.getInt(KEY_NOTIFICATION_HOUR, 7).coerceIn(4, 21)

    fun getNotificationMinute(): Int = prefs.getInt(KEY_NOTIFICATION_MINUTE, 30).coerceIn(0, 59)

    fun saveNotificationTime(hourOfDay: Int, minute: Int) {
        prefs.edit()
            .putInt(KEY_NOTIFICATION_HOUR, hourOfDay.coerceIn(4, 21))
            .putInt(KEY_NOTIFICATION_MINUTE, minute.coerceIn(0, 59))
            .apply()
    }

    fun getNotificationSignificances(): Set<com.example.data.holidays.CulturalSignificance> {
        val raw = prefs.getStringSet(KEY_NOTIFICATION_SIGNIFICANCES, null)
            ?: return com.example.data.holidays.CulturalSignificance.entries.toSet()
        return raw.mapNotNull { name ->
            runCatching { com.example.data.holidays.CulturalSignificance.valueOf(name) }.getOrNull()
        }.toSet()
    }

    fun saveNotificationSignificances(significances: Set<com.example.data.holidays.CulturalSignificance>) {
        prefs.edit()
            .putStringSet(KEY_NOTIFICATION_SIGNIFICANCES, significances.map { it.name }.toSet())
            .apply()
    }

    fun getMutedHolidayAlertKeys(): Set<String> =
        prefs.getStringSet(KEY_MUTED_HOLIDAY_ALERT_KEYS, emptySet())?.toSet().orEmpty()

    fun saveMutedHolidayAlertKeys(keys: Set<String>) {
        prefs.edit()
            .putStringSet(KEY_MUTED_HOLIDAY_ALERT_KEYS, keys)
            .apply()
    }

    fun getDailyPanchangNotificationsEnabled(): Boolean =
        prefs.getBoolean(KEY_DAILY_PANCHANG_NOTIFICATIONS_ENABLED, true)

    fun getDailyPanchangNotificationHour(): Int =
        prefs.getInt(KEY_DAILY_PANCHANG_NOTIFICATION_HOUR, 6).coerceIn(4, 21)

    fun saveDailyPanchangNotificationPreferences(
        enabled: Boolean,
        hourOfDay: Int
    ) {
        prefs.edit()
            .putBoolean(KEY_DAILY_PANCHANG_NOTIFICATIONS_ENABLED, enabled)
            .putInt(KEY_DAILY_PANCHANG_NOTIFICATION_HOUR, hourOfDay.coerceIn(4, 21))
            .apply()
    }

    fun getPanchangAlarmPreferences(): com.example.notifications.PanchangAlarmPreferences =
        com.example.notifications.PanchangAlarmPreferences(
            dailyPanchangEnabled = prefs.getBoolean(KEY_ALARM_DAILY_PANCHANG_ENABLED, true),
            dailyPanchangHour = prefs.getInt(KEY_ALARM_DAILY_PANCHANG_HOUR, 6).coerceIn(4, 21),
            dailyPanchangMinute = prefs.getInt(KEY_ALARM_DAILY_PANCHANG_MINUTE, 30).coerceIn(0, 59),
            sunriseEnabled = prefs.getBoolean(KEY_ALARM_SUNRISE_ENABLED, true),
            sunsetEnabled = prefs.getBoolean(KEY_ALARM_SUNSET_ENABLED, true),
            sunLeadMinutes = prefs.getInt(KEY_ALARM_SUN_LEAD_MINUTES, 10).coerceIn(0, 60),
            vratFastEnabled = prefs.getBoolean(KEY_ALARM_VRAT_ENABLED, true),
            vratEveningBeforeEnabled = prefs.getBoolean(KEY_ALARM_VRAT_EVENING_BEFORE, true),
            vratEveningHour = prefs.getInt(KEY_ALARM_VRAT_EVENING_HOUR, 20).coerceIn(17, 22),
            pratahSandhyaEnabled = prefs.getBoolean(KEY_ALARM_PRATAH_SANDHYA_ENABLED, false),
            madhyahnaSandhyaEnabled = prefs.getBoolean(KEY_ALARM_MADHYAHNA_SANDHYA_ENABLED, false),
            sayamSandhyaEnabled = prefs.getBoolean(KEY_ALARM_SAYAM_SANDHYA_ENABLED, false),
            sandhyaLeadMinutes = prefs.getInt(KEY_ALARM_SANDHYA_LEAD_MINUTES, 24).coerceIn(0, 60),
            ekadashiReminderEnabled = prefs.getBoolean(KEY_ALARM_EKADASHI_ENABLED, false),
            ekadashiEveningBeforeEnabled = prefs.getBoolean(KEY_ALARM_EKADASHI_EVE_BEFORE, true),
            pradoshamReminderEnabled = prefs.getBoolean(KEY_ALARM_PRADOSHAM_ENABLED, false),
            pradoshamLeadMinutes = prefs.getInt(KEY_ALARM_PRADOSHAM_LEAD_MINUTES, 30).coerceIn(0, 120)
        )

    fun savePanchangAlarmPreferences(alarmPrefs: com.example.notifications.PanchangAlarmPreferences) {
        prefs.edit()
            .putBoolean(KEY_ALARM_DAILY_PANCHANG_ENABLED, alarmPrefs.dailyPanchangEnabled)
            .putInt(KEY_ALARM_DAILY_PANCHANG_HOUR, alarmPrefs.dailyPanchangHour.coerceIn(4, 21))
            .putInt(KEY_ALARM_DAILY_PANCHANG_MINUTE, alarmPrefs.dailyPanchangMinute.coerceIn(0, 59))
            .putBoolean(KEY_ALARM_SUNRISE_ENABLED, alarmPrefs.sunriseEnabled)
            .putBoolean(KEY_ALARM_SUNSET_ENABLED, alarmPrefs.sunsetEnabled)
            .putInt(KEY_ALARM_SUN_LEAD_MINUTES, alarmPrefs.sunLeadMinutes.coerceIn(0, 60))
            .putBoolean(KEY_ALARM_VRAT_ENABLED, alarmPrefs.vratFastEnabled)
            .putBoolean(KEY_ALARM_VRAT_EVENING_BEFORE, alarmPrefs.vratEveningBeforeEnabled)
            .putInt(KEY_ALARM_VRAT_EVENING_HOUR, alarmPrefs.vratEveningHour.coerceIn(17, 22))
            .putBoolean(KEY_ALARM_PRATAH_SANDHYA_ENABLED, alarmPrefs.pratahSandhyaEnabled)
            .putBoolean(KEY_ALARM_MADHYAHNA_SANDHYA_ENABLED, alarmPrefs.madhyahnaSandhyaEnabled)
            .putBoolean(KEY_ALARM_SAYAM_SANDHYA_ENABLED, alarmPrefs.sayamSandhyaEnabled)
            .putInt(KEY_ALARM_SANDHYA_LEAD_MINUTES, alarmPrefs.sandhyaLeadMinutes.coerceIn(0, 60))
            .putBoolean(KEY_ALARM_EKADASHI_ENABLED, alarmPrefs.ekadashiReminderEnabled)
            .putBoolean(KEY_ALARM_EKADASHI_EVE_BEFORE, alarmPrefs.ekadashiEveningBeforeEnabled)
            .putBoolean(KEY_ALARM_PRADOSHAM_ENABLED, alarmPrefs.pradoshamReminderEnabled)
            .putInt(KEY_ALARM_PRADOSHAM_LEAD_MINUTES, alarmPrefs.pradoshamLeadMinutes.coerceIn(0, 120))
            .apply()
    }

    fun getLastNotifiedPanchangDateIso(): String? =
        prefs.getString(KEY_LAST_NOTIFIED_PANCHANG_DATE_ISO, null)

    fun setLastNotifiedPanchangDateIso(dateIso: String) {
        prefs.edit().putString(KEY_LAST_NOTIFIED_PANCHANG_DATE_ISO, dateIso).apply()
    }

    fun getNotifiedFestivalKeys(): Set<String> =
        prefs.getStringSet(KEY_NOTIFIED_FESTIVAL_KEYS, emptySet())?.toSet() ?: emptySet()

    fun markFestivalsNotified(newKeys: Set<String>) {
        if (newKeys.isEmpty()) return
        val merged = (getNotifiedFestivalKeys() + newKeys).toList().takeLast(200).toSet()
        prefs.edit().putStringSet(KEY_NOTIFIED_FESTIVAL_KEYS, merged).apply()
    }

    fun getNotifiedEventKeys(): Set<String> =
        prefs.getStringSet(KEY_NOTIFIED_EVENT_KEYS, emptySet())?.toSet() ?: emptySet()

    fun markEventRemindersNotified(newKeys: Set<String>) {
        if (newKeys.isEmpty()) return
        val merged = (getNotifiedEventKeys() + newKeys).toList().takeLast(300).toSet()
        prefs.edit().putStringSet(KEY_NOTIFIED_EVENT_KEYS, merged).apply()
    }

    // --- Auspicious Muhurat Local Notification Preferences ---

    fun getMuhuratNotificationsEnabled(): Boolean =
        prefs.getBoolean(KEY_MUHURAT_NOTIFICATIONS_ENABLED, true)

    fun getMuhuratNotificationLeadDays(): Int =
        prefs.getInt(KEY_MUHURAT_NOTIFICATION_LEAD_DAYS, 3).coerceIn(0, 14)

    fun getMuhuratIncludeDailyWindows(): Boolean =
        prefs.getBoolean(KEY_MUHURAT_INCLUDE_DAILY_WINDOWS, true)

    fun getMuhuratAlertCeremonies(): Set<MuhuratCeremony> {
        val raw = prefs.getStringSet(KEY_MUHURAT_ALERT_CEREMONIES, null)
            ?: return setOf(
                MuhuratCeremony.VIVAH,
                MuhuratCeremony.GRIHA_PRAVESH,
                MuhuratCeremony.BUSINESS_LAUNCH
            )
        return raw.mapNotNull { name ->
            runCatching { MuhuratCeremony.valueOf(name) }.getOrNull()
        }.toSet()
    }

    fun saveMuhuratNotificationPreferences(
        enabled: Boolean,
        leadDays: Int,
        includeDailyWindows: Boolean,
        ceremonies: Set<MuhuratCeremony>
    ) {
        prefs.edit()
            .putBoolean(KEY_MUHURAT_NOTIFICATIONS_ENABLED, enabled)
            .putInt(KEY_MUHURAT_NOTIFICATION_LEAD_DAYS, leadDays.coerceIn(0, 14))
            .putBoolean(KEY_MUHURAT_INCLUDE_DAILY_WINDOWS, includeDailyWindows)
            .putStringSet(KEY_MUHURAT_ALERT_CEREMONIES, ceremonies.map { it.name }.toSet())
            .apply()
    }

    fun getNotifiedMuhuratKeys(): Set<String> =
        prefs.getStringSet(KEY_NOTIFIED_MUHURAT_KEYS, emptySet())?.toSet() ?: emptySet()

    fun markMuhuratsNotified(newKeys: Set<String>) {
        if (newKeys.isEmpty()) return
        val merged = (getNotifiedMuhuratKeys() + newKeys).toList().takeLast(250).toSet()
        prefs.edit().putStringSet(KEY_NOTIFIED_MUHURAT_KEYS, merged).apply()
    }

    // --- Timed Intraday Auspicious Push & Firebase Cloud Messaging (FCM) Preferences ---

    fun getEnabledAuspiciousPushWindows(): Set<AuspiciousPushWindow> {
        val raw = prefs.getStringSet(KEY_AUSPICIOUS_PUSH_WINDOWS, null)
            ?: return AuspiciousPushWindow.DEFAULT_ENABLED
        return raw.mapNotNull { AuspiciousPushWindow.byId(it) }.toSet()
    }

    fun saveEnabledAuspiciousPushWindows(windows: Set<AuspiciousPushWindow>) {
        prefs.edit()
            .putStringSet(KEY_AUSPICIOUS_PUSH_WINDOWS, windows.map { it.id }.toSet())
            .apply()
    }

    fun getAuspiciousPushLeadMinutes(): Int =
        prefs.getInt(KEY_AUSPICIOUS_PUSH_LEAD_MINUTES, 15).coerceIn(0, 60)

    fun saveAuspiciousPushLeadMinutes(minutes: Int) {
        prefs.edit()
            .putInt(KEY_AUSPICIOUS_PUSH_LEAD_MINUTES, minutes.coerceIn(0, 60))
            .apply()
    }

    fun getFcmPushEnabled(): Boolean =
        prefs.getBoolean(KEY_FCM_PUSH_ENABLED, true)

    fun saveFcmPushEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_FCM_PUSH_ENABLED, enabled).apply()
    }

    fun getFcmToken(): String? = prefs.getString(KEY_FCM_TOKEN, null)

    fun saveFcmToken(token: String) {
        prefs.edit().putString(KEY_FCM_TOKEN, token).apply()
    }

    fun getSubscribedFcmTopics(): Set<String> =
        prefs.getStringSet(KEY_FCM_SUBSCRIBED_TOPICS, emptySet())?.toSet() ?: emptySet()

    fun saveSubscribedFcmTopics(topics: Set<String>) {
        prefs.edit().putStringSet(KEY_FCM_SUBSCRIBED_TOPICS, topics).apply()
    }

    fun cacheSyncedEventsForReminders(events: List<CalendarEvent>) {
        prefs.edit().putString(KEY_CACHED_SYNCED_EVENTS_JSON, serializeEventsToJson(events)).apply()
    }

    fun getCachedReminderEvents(): List<CalendarEvent> =
        deserializeEventsFromJson(prefs.getString(KEY_CACHED_SYNCED_EVENTS_JSON, null), fallbackUserId = "")

    fun getGuestEvents(): List<CalendarEvent> = _eventsFlow.value

    fun addEvent(
        title: String,
        notes: String?,
        dateIso: String,
        timeLabel: String?,
        category: EventCategory,
        stateCode: String?,
        languageCode: String,
        reminderEnabled: Boolean = false,
        reminderLeadDays: Int = 0
    ) {
        val cleanTitle = title.trim()
        require(cleanTitle.isNotEmpty() && cleanTitle.length <= 120) {
            "Event title must be between 1 and 120 characters."
        }
        require(DATE_ISO_REGEX.matches(dateIso)) {
            "Date must use YYYY-MM-DD format."
        }
        val newEvent = CalendarEvent(
            id = "local_${UUID.randomUUID()}",
            userId = "guest",
            title = cleanTitle,
            notes = notes?.trim()?.take(1000)?.takeIf { it.isNotEmpty() },
            dateIso = dateIso,
            timeLabel = timeLabel?.trim()?.take(32)?.takeIf { it.isNotEmpty() },
            category = category.name,
            stateCode = stateCode?.trim()?.take(32)?.takeIf { it.isNotEmpty() },
            languageCode = languageCode.trim().take(8).ifBlank { "en" },
            reminderEnabled = reminderEnabled,
            reminderLeadDays = reminderLeadDays.coerceIn(0, 14)
        )
        val updated = (_eventsFlow.value + newEvent)
            .sortedWith(compareBy({ it.dateIso }, { it.timeLabel.orEmpty() }, { it.title }))
        persistEvents(updated)
    }

    fun updateEvent(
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
    ) {
        val cleanTitle = title.trim()
        require(cleanTitle.isNotEmpty() && cleanTitle.length <= 120) {
            "Event title must be between 1 and 120 characters."
        }
        require(DATE_ISO_REGEX.matches(dateIso)) {
            "Date must use YYYY-MM-DD format."
        }
        val updated = _eventsFlow.value.map { existing ->
            if (existing.id == eventId) {
                existing.copy(
                    title = cleanTitle,
                    notes = notes?.trim()?.take(1000)?.takeIf { it.isNotEmpty() },
                    dateIso = dateIso,
                    timeLabel = timeLabel?.trim()?.take(32)?.takeIf { it.isNotEmpty() },
                    category = category.name,
                    stateCode = stateCode?.trim()?.take(32)?.takeIf { it.isNotEmpty() },
                    languageCode = languageCode.trim().take(8).ifBlank { "en" },
                    reminderEnabled = reminderEnabled,
                    reminderLeadDays = reminderLeadDays.coerceIn(0, 14)
                )
            } else {
                existing
            }
        }.sortedWith(compareBy({ it.dateIso }, { it.timeLabel.orEmpty() }, { it.title }))
        persistEvents(updated)
    }

    fun deleteEvent(eventId: String) {
        val updated = _eventsFlow.value.filterNot { it.id == eventId }
        persistEvents(updated)
    }

    fun removeEventsByIds(ids: Set<String>) {
        if (ids.isEmpty()) return
        val updated = _eventsFlow.value.filterNot { it.id in ids }
        persistEvents(updated)
    }

    private fun persistEvents(events: List<CalendarEvent>) {
        prefs.edit().putString(KEY_EVENTS_JSON, serializeEventsToJson(events)).apply()
        _eventsFlow.value = events
    }

    private fun loadEventsFromPrefs(): List<CalendarEvent> =
        deserializeEventsFromJson(prefs.getString(KEY_EVENTS_JSON, null), fallbackUserId = "guest")

    private fun serializeEventsToJson(events: List<CalendarEvent>): String {
        val array = JSONArray()
        events.forEach { evt ->
            array.put(
                JSONObject().apply {
                    put("id", evt.id)
                    put("userId", evt.userId)
                    put("title", evt.title)
                    put("notes", evt.notes ?: JSONObject.NULL)
                    put("dateIso", evt.dateIso)
                    put("timeLabel", evt.timeLabel ?: JSONObject.NULL)
                    put("category", evt.category)
                    put("stateCode", evt.stateCode ?: JSONObject.NULL)
                    put("languageCode", evt.languageCode)
                    put("reminderEnabled", evt.reminderEnabled)
                    put("reminderLeadDays", evt.reminderLeadDays.coerceIn(0, 14))
                }
            )
        }
        return array.toString()
    }

    private fun deserializeEventsFromJson(raw: String?, fallbackUserId: String): List<CalendarEvent> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    add(
                        CalendarEvent(
                            id = obj.optString("id"),
                            userId = obj.optString("userId", fallbackUserId).ifBlank { fallbackUserId },
                            title = obj.optString("title"),
                            notes = obj.optString("notes").takeIf { it.isNotBlank() && it != "null" },
                            dateIso = obj.optString("dateIso"),
                            timeLabel = obj.optString("timeLabel").takeIf { it.isNotBlank() && it != "null" },
                            category = obj.optString("category", EventCategory.PERSONAL.name),
                            stateCode = obj.optString("stateCode").takeIf { it.isNotBlank() && it != "null" },
                            languageCode = obj.optString("languageCode", "en"),
                            reminderEnabled = obj.optBoolean("reminderEnabled", false),
                            reminderLeadDays = obj.optInt("reminderLeadDays", 0).coerceIn(0, 14)
                        )
                    )
                }
            }.sortedWith(compareBy({ it.dateIso }, { it.timeLabel.orEmpty() }, { it.title }))
        } catch (_: Exception) {
            emptyList()
        }
    }

    // --- Lunar Anniversaries (Janma-Tithi, Shraddha, Vivah-Tithi) ---

    fun addLunarAnniversary(
        title: String,
        personName: String,
        type: LunarAnniversaryType,
        masaIndex: Int,
        isShukla: Boolean,
        tithiNumber: Int,
        notes: String = "",
        reminderLeadDays: Int = 2
    ): LunarAnniversaryRecord {
        val record = LunarAnniversaryRecord(
            id = "tithi_${UUID.randomUUID()}",
            title = title.trim().ifBlank { type.label }.take(100),
            personName = personName.trim().take(80),
            type = type,
            masaIndex = masaIndex.coerceIn(0, 11),
            isShukla = isShukla,
            tithiNumber = tithiNumber.coerceIn(1, 15),
            notes = notes.trim().take(300),
            reminderLeadDays = reminderLeadDays.coerceIn(0, 14)
        )
        val updated = _lunarAnniversariesFlow.value + record
        persistLunarAnniversaries(updated)
        return record
    }

    fun deleteLunarAnniversary(id: String) {
        val updated = _lunarAnniversariesFlow.value.filterNot { it.id == id }
        persistLunarAnniversaries(updated)
    }

    private fun persistLunarAnniversaries(list: List<LunarAnniversaryRecord>) {
        val arr = JSONArray()
        list.forEach { rec ->
            arr.put(
                JSONObject().apply {
                    put("id", rec.id)
                    put("title", rec.title)
                    put("personName", rec.personName)
                    put("type", rec.type.name)
                    put("masaIndex", rec.masaIndex)
                    put("isShukla", rec.isShukla)
                    put("tithiNumber", rec.tithiNumber)
                    put("notes", rec.notes)
                    put("reminderLeadDays", rec.reminderLeadDays)
                }
            )
        }
        prefs.edit().putString(KEY_LUNAR_ANNIVERSARIES_JSON, arr.toString()).apply()
        _lunarAnniversariesFlow.value = list
    }

    private fun loadLunarAnniversariesFromPrefs(): List<LunarAnniversaryRecord> {
        val raw = prefs.getString(KEY_LUNAR_ANNIVERSARIES_JSON, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val typeName = obj.optString("type", LunarAnniversaryType.JANMA_TITHI.name)
                    val parsedType = LunarAnniversaryType.entries.firstOrNull { it.name == typeName }
                        ?: LunarAnniversaryType.JANMA_TITHI
                    add(
                        LunarAnniversaryRecord(
                            id = obj.optString("id").ifBlank { "tithi_$i" },
                            title = obj.optString("title", parsedType.label),
                            personName = obj.optString("personName", ""),
                            type = parsedType,
                            masaIndex = obj.optInt("masaIndex", 0).coerceIn(0, 11),
                            isShukla = obj.optBoolean("isShukla", true),
                            tithiNumber = obj.optInt("tithiNumber", 1).coerceIn(1, 15),
                            notes = obj.optString("notes", ""),
                            reminderLeadDays = obj.optInt("reminderLeadDays", 2).coerceIn(0, 14)
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    // --- Dynamic Daily Sankalp Profile ---

    fun saveSankalpProfile(devoteeName: String, gotra: String, ishtaDevata: String) {
        val updated = SankalpProfile(
            devoteeName = devoteeName.trim().take(80),
            gotra = gotra.trim().ifBlank { "Kashyapa" }.take(60),
            ishtaDevata = ishtaDevata.trim().ifBlank { "Shree Jagannath / Narayana" }.take(80)
        )
        prefs.edit()
            .putString(KEY_SANKALP_NAME, updated.devoteeName)
            .putString(KEY_SANKALP_GOTRA, updated.gotra)
            .putString(KEY_SANKALP_ISHTA, updated.ishtaDevata)
            .apply()
        _sankalpProfileFlow.value = updated
    }

    private fun loadSankalpProfileFromPrefs(): SankalpProfile = SankalpProfile(
        devoteeName = prefs.getString(KEY_SANKALP_NAME, "") ?: "",
        gotra = prefs.getString(KEY_SANKALP_GOTRA, "Kashyapa") ?: "Kashyapa",
        ishtaDevata = prefs.getString(KEY_SANKALP_ISHTA, "Shree Jagannath / Narayana") ?: "Shree Jagannath / Narayana"
    )

    // --- 108-Bead Japamala Counter with Daily Auto-Rollover ---

    fun rolloverJapamalaDateIfNeeded(todayIso: String) {
        val current = _japamalaStateFlow.value
        if (current.lastActiveDateIso.isNotBlank() && current.lastActiveDateIso != todayIso) {
            persistJapamalaState(
                current.copy(
                    completedMalasToday = 0,
                    lastActiveDateIso = todayIso
                )
            )
        } else if (current.lastActiveDateIso.isBlank()) {
            persistJapamalaState(current.copy(lastActiveDateIso = todayIso))
        }
    }

    fun incrementJapamalaBead(todayIso: String): Boolean {
        rolloverJapamalaDateIfNeeded(todayIso)
        val current = _japamalaStateFlow.value
        val nextBead = current.beadCount + 1
        return if (nextBead >= 108) {
            persistJapamalaState(
                current.copy(
                    beadCount = 0,
                    completedMalasToday = current.completedMalasToday + 1,
                    totalLifetimeMalas = current.totalLifetimeMalas + 1,
                    lastActiveDateIso = todayIso
                )
            )
            true // Completed a full 108-bead Mala!
        } else {
            persistJapamalaState(
                current.copy(
                    beadCount = nextBead,
                    lastActiveDateIso = todayIso
                )
            )
            false
        }
    }

    fun resetJapamalaBeads(todayIso: String) {
        val current = _japamalaStateFlow.value
        persistJapamalaState(current.copy(beadCount = 0, lastActiveDateIso = todayIso))
    }

    fun selectJapamalaMantra(mantraId: String) {
        val current = _japamalaStateFlow.value
        persistJapamalaState(current.copy(activeMantraId = mantraId))
    }

    private fun persistJapamalaState(state: JapamalaState) {
        prefs.edit()
            .putInt(KEY_JAPA_BEAD_COUNT, state.beadCount)
            .putInt(KEY_JAPA_MALAS_TODAY, state.completedMalasToday)
            .putInt(KEY_JAPA_TOTAL_MALAS, state.totalLifetimeMalas)
            .putString(KEY_JAPA_MANTRA_ID, state.activeMantraId)
            .putString(KEY_JAPA_LAST_DATE_ISO, state.lastActiveDateIso)
            .apply()
        _japamalaStateFlow.value = state
    }

    private fun loadJapamalaStateFromPrefs(): JapamalaState = JapamalaState(
        beadCount = prefs.getInt(KEY_JAPA_BEAD_COUNT, 0).coerceIn(0, 107),
        completedMalasToday = prefs.getInt(KEY_JAPA_MALAS_TODAY, 0).coerceAtLeast(0),
        totalLifetimeMalas = prefs.getInt(KEY_JAPA_TOTAL_MALAS, 0).coerceAtLeast(0),
        activeMantraId = prefs.getString(KEY_JAPA_MANTRA_ID, "om_namah_shivaya") ?: "om_namah_shivaya",
        lastActiveDateIso = prefs.getString(KEY_JAPA_LAST_DATE_ISO, "") ?: ""
    )

    fun saveKundliMatch(record: SavedKundliMatchRecord) {
        val current = _savedKundliMatchesFlow.value.toMutableList()
        val existingIdx = current.indexOfFirst { it.id == record.id }
        if (existingIdx >= 0) {
            current.removeAt(existingIdx)
        }
        current.add(0, record)
        val trimmed = current.take(20)
        prefs.edit()
            .putString(KEY_SAVED_KUNDLI_MATCHES_JSON, SavedKundliMatchSerializer.toJsonArrayString(trimmed))
            .apply()
        _savedKundliMatchesFlow.value = trimmed
    }

    fun deleteKundliMatch(id: String) {
        val updated = _savedKundliMatchesFlow.value.filterNot { it.id == id }
        prefs.edit()
            .putString(KEY_SAVED_KUNDLI_MATCHES_JSON, SavedKundliMatchSerializer.toJsonArrayString(updated))
            .apply()
        _savedKundliMatchesFlow.value = updated
    }

    private fun loadSavedKundliMatchesFromPrefs(): List<SavedKundliMatchRecord> =
        SavedKundliMatchSerializer.fromJsonArrayString(prefs.getString(KEY_SAVED_KUNDLI_MATCHES_JSON, null))

    // --- Panchak, Bhadra & Gandmool Auto-Alert Preference ---

    fun getPanchakBhadraAlertsEnabled(): Boolean =
        prefs.getBoolean(KEY_PANCHAK_BHADRA_ALERTS_ENABLED, true)

    fun setPanchakBhadraAlertsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_PANCHAK_BHADRA_ALERTS_ENABLED, enabled).apply()
        _panchakBhadraAlertsEnabledFlow.value = enabled
    }

    // --- Shraddha & Tarpan Vidhi Checklist ---

    fun getCheckedTarpanStepIds(): Set<String> =
        prefs.getStringSet(KEY_CHECKED_TARPAN_STEP_IDS, emptySet())?.toSet() ?: emptySet()

    fun toggleTarpanStepChecked(stepId: String): Set<String> {
        val current = getCheckedTarpanStepIds().toMutableSet()
        if (!current.add(stepId)) current.remove(stepId)
        prefs.edit().putStringSet(KEY_CHECKED_TARPAN_STEP_IDS, current).apply()
        _checkedTarpanStepIdsFlow.value = current
        return current
    }

    fun clearTarpanChecklist() {
        prefs.edit().remove(KEY_CHECKED_TARPAN_STEP_IDS).apply()
        _checkedTarpanStepIdsFlow.value = emptySet()
    }

    // --- Festival & Samagri Budget + Guest RSVP Organizer ---

    fun seedFestivalPlansIfEmpty(seeded: List<FestivalPlanProject>) {
        if (_festivalPlanProjectsFlow.value.isEmpty() && seeded.isNotEmpty()) {
            persistFestivalPlans(seeded)
        }
    }

    fun addOrUpdateFestivalPlan(project: FestivalPlanProject) {
        val list = _festivalPlanProjectsFlow.value.toMutableList()
        val idx = list.indexOfFirst { it.id == project.id }
        if (idx >= 0) list[idx] = project else list.add(0, project)
        persistFestivalPlans(list)
    }

    fun deleteFestivalPlan(projectId: String) {
        persistFestivalPlans(_festivalPlanProjectsFlow.value.filterNot { it.id == projectId })
    }

    fun addBudgetLineItem(
        projectId: String,
        name: String,
        category: BudgetItemCategory,
        plannedInr: Int,
        assignedTo: String
    ) {
        val cleanName = name.trim()
        if (cleanName.isBlank()) return
        val updated = _festivalPlanProjectsFlow.value.map { p ->
            if (p.id != projectId) p
            else p.copy(
                budgetItems = p.budgetItems + BudgetLineItem(
                    id = "bi_${UUID.randomUUID().toString().take(8)}",
                    name = cleanName,
                    category = category,
                    plannedInr = plannedInr.coerceAtLeast(0),
                    spentInr = 0,
                    assignedTo = assignedTo.trim().ifBlank { "Family" },
                    isPurchased = false
                )
            )
        }
        persistFestivalPlans(updated)
    }

    fun toggleBudgetItemPurchased(projectId: String, itemId: String) {
        val updated = _festivalPlanProjectsFlow.value.map { p ->
            if (p.id != projectId) p
            else p.copy(
                budgetItems = p.budgetItems.map { item ->
                    if (item.id != itemId) item
                    else {
                        val nextChecked = !item.isPurchased
                        item.copy(
                            isPurchased = nextChecked,
                            spentInr = if (nextChecked && item.spentInr == 0) item.plannedInr else if (!nextChecked) 0 else item.spentInr
                        )
                    }
                }
            )
        }
        persistFestivalPlans(updated)
    }

    fun deleteBudgetItem(projectId: String, itemId: String) {
        val updated = _festivalPlanProjectsFlow.value.map { p ->
            if (p.id != projectId) p
            else p.copy(budgetItems = p.budgetItems.filterNot { it.id == itemId })
        }
        persistFestivalPlans(updated)
    }

    fun addGuestRsvp(
        projectId: String,
        name: String,
        guestCount: Int,
        dietaryPref: GuestDietaryPref,
        note: String = ""
    ) {
        val cleanName = name.trim()
        if (cleanName.isBlank()) return
        val updated = _festivalPlanProjectsFlow.value.map { p ->
            if (p.id != projectId) p
            else p.copy(
                guests = p.guests + GuestRsvpEntry(
                    id = "guest_${UUID.randomUUID().toString().take(8)}",
                    name = cleanName,
                    contactNote = note.trim(),
                    guestCount = guestCount.coerceIn(1, 50),
                    status = RsvpStatus.INVITED,
                    dietaryPref = dietaryPref
                )
            )
        }
        persistFestivalPlans(updated)
    }

    fun cycleGuestRsvpStatus(projectId: String, guestId: String) {
        val updated = _festivalPlanProjectsFlow.value.map { p ->
            if (p.id != projectId) p
            else p.copy(
                guests = p.guests.map { g ->
                    if (g.id == guestId) g.copy(status = g.status.next()) else g
                }
            )
        }
        persistFestivalPlans(updated)
    }

    fun deleteGuestRsvp(projectId: String, guestId: String) {
        val updated = _festivalPlanProjectsFlow.value.map { p ->
            if (p.id != projectId) p
            else p.copy(guests = p.guests.filterNot { it.id == guestId })
        }
        persistFestivalPlans(updated)
    }

    private fun persistFestivalPlans(projects: List<FestivalPlanProject>) {
        prefs.edit()
            .putString(KEY_FESTIVAL_PLANS_JSON, FestivalBudgetRsvpEngine.toJsonArrayString(projects))
            .apply()
        _festivalPlanProjectsFlow.value = projects
    }

    private fun loadFestivalPlanProjectsFromPrefs(): List<FestivalPlanProject> =
        FestivalBudgetRsvpEngine.fromJsonArrayString(prefs.getString(KEY_FESTIVAL_PLANS_JSON, null))

    // --- Interactive Daily Panchang Quiz & Learning Streak ---

    fun rolloverQuizDateIfNeeded(todayIso: String) {
        val current = _quizProgressFlow.value
        if (current.activeDateIso != todayIso) {
            val resetAnswers = current.copy(
                activeDateIso = todayIso,
                todaySelectedAnswers = emptyMap()
            )
            persistQuizProgress(resetAnswers)
        }
    }

    fun submitQuizAnswer(
        todayIso: String,
        questionIndex: Int,
        optionIndex: Int,
        totalQuestions: Int,
        isCorrect: Boolean
    ) {
        val base = if (_quizProgressFlow.value.activeDateIso == todayIso) {
            _quizProgressFlow.value
        } else {
            _quizProgressFlow.value.copy(activeDateIso = todayIso, todaySelectedAnswers = emptyMap())
        }
        if (base.todaySelectedAnswers.containsKey(questionIndex)) return

        val nextSelected = base.todaySelectedAnswers + (questionIndex to optionIndex)
        val xpEarned = if (isCorrect) 15 else 5
        val finishedDayNow = nextSelected.size >= totalQuestions && base.lastCompletedDateIso != todayIso
        val nextStreak = if (finishedDayNow) {
            val isConsecutive = isPreviousDayIso(base.lastCompletedDateIso, todayIso)
            if (isConsecutive) base.currentStreak + 1 else 1
        } else {
            base.currentStreak
        }
        val nextBest = maxOf(base.bestStreak, nextStreak)
        val updated = base.copy(
            currentStreak = nextStreak,
            bestStreak = nextBest,
            totalXp = base.totalXp + xpEarned + if (finishedDayNow) 20 else 0,
            totalQuestionsAnswered = base.totalQuestionsAnswered + 1,
            totalCorrectAnswers = base.totalCorrectAnswers + if (isCorrect) 1 else 0,
            lastCompletedDateIso = if (finishedDayNow) todayIso else base.lastCompletedDateIso,
            activeDateIso = todayIso,
            todaySelectedAnswers = nextSelected
        )
        persistQuizProgress(updated)
    }

    private fun isPreviousDayIso(prevIso: String, todayIso: String): Boolean {
        if (!DATE_ISO_REGEX.matches(prevIso) || !DATE_ISO_REGEX.matches(todayIso)) return false
        return runCatching {
            val pParts = prevIso.split("-").map { it.toInt() }
            val tParts = todayIso.split("-").map { it.toInt() }
            val pCal = Calendar.getInstance().apply {
                set(pParts[0], pParts[1] - 1, pParts[2], 0, 0, 0)
                set(Calendar.MILLISECOND, 0)
                add(Calendar.DAY_OF_MONTH, 1)
            }
            val expected = "%04d-%02d-%02d".format(
                pCal.get(Calendar.YEAR),
                pCal.get(Calendar.MONTH) + 1,
                pCal.get(Calendar.DAY_OF_MONTH)
            )
            expected == "%04d-%02d-%02d".format(tParts[0], tParts[1], tParts[2])
        }.getOrDefault(false)
    }

    private fun persistQuizProgress(state: QuizLearningProgress) {
        val ansObj = JSONObject()
        state.todaySelectedAnswers.forEach { (qIdx, optIdx) -> ansObj.put(qIdx.toString(), optIdx) }
        prefs.edit()
            .putInt(KEY_QUIZ_CURRENT_STREAK, state.currentStreak)
            .putInt(KEY_QUIZ_BEST_STREAK, state.bestStreak)
            .putInt(KEY_QUIZ_TOTAL_XP, state.totalXp)
            .putInt(KEY_QUIZ_TOTAL_Q, state.totalQuestionsAnswered)
            .putInt(KEY_QUIZ_TOTAL_CORRECT, state.totalCorrectAnswers)
            .putString(KEY_QUIZ_LAST_COMPLETED_ISO, state.lastCompletedDateIso)
            .putString(KEY_QUIZ_ACTIVE_ISO, state.activeDateIso)
            .putString(KEY_QUIZ_TODAY_ANSWERS_JSON, ansObj.toString())
            .apply()
        _quizProgressFlow.value = state
    }

    private fun loadQuizProgressFromPrefs(): QuizLearningProgress {
        val rawAns = prefs.getString(KEY_QUIZ_TODAY_ANSWERS_JSON, null)
        val parsedAns = if (!rawAns.isNullOrBlank()) {
            runCatching {
                val obj = JSONObject(rawAns)
                buildMap<Int, Int> {
                    val keys = obj.keys()
                    while (keys.hasNext()) {
                        val k = keys.next()
                        k.toIntOrNull()?.let { q -> put(q, obj.optInt(k, 0)) }
                    }
                }
            }.getOrDefault(emptyMap())
        } else {
            emptyMap()
        }
        return QuizLearningProgress(
            currentStreak = prefs.getInt(KEY_QUIZ_CURRENT_STREAK, 0).coerceAtLeast(0),
            bestStreak = prefs.getInt(KEY_QUIZ_BEST_STREAK, 0).coerceAtLeast(0),
            totalXp = prefs.getInt(KEY_QUIZ_TOTAL_XP, 0).coerceAtLeast(0),
            totalQuestionsAnswered = prefs.getInt(KEY_QUIZ_TOTAL_Q, 0).coerceAtLeast(0),
            totalCorrectAnswers = prefs.getInt(KEY_QUIZ_TOTAL_CORRECT, 0).coerceAtLeast(0),
            lastCompletedDateIso = prefs.getString(KEY_QUIZ_LAST_COMPLETED_ISO, "") ?: "",
            activeDateIso = prefs.getString(KEY_QUIZ_ACTIVE_ISO, "") ?: "",
            todaySelectedAnswers = parsedAns
        )
    }

    companion object {
        const val PREFS_NAME = "bharat_calendar_guest_prefs"
        private const val KEY_LANGUAGE = "preferred_language_code"
        private const val KEY_HAS_SELECTED_LANGUAGE = "has_selected_language"
        private const val KEY_FOLLOW_SYSTEM_LANGUAGE = "follow_system_language"

        /**
         * Reads the user's effective app language code for [android.app.Activity.attachBaseContext].
         * Returns `null` when "Follow Device System Language" is enabled so Android resolves
         * system resources directly.
         */
        fun readEffectiveLanguageCode(context: Context): String? {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            if (prefs.getBoolean(KEY_FOLLOW_SYSTEM_LANGUAGE, false)) {
                return null
            }
            val stored = prefs.getString(KEY_LANGUAGE, null) ?: return null
            return I18nLocaleManager.normalizeLanguageCode(stored)
        }

        private const val KEY_STATE = "selected_state_code"
        private const val KEY_NATIVE_NUMERALS = "use_native_numerals"
        private const val KEY_LATITUDE = "last_latitude_bits"
        private const val KEY_LONGITUDE = "last_longitude_bits"
        private const val KEY_LOCALITY = "last_locality"
        private const val KEY_NOTIFICATIONS_ENABLED = "festival_notifications_enabled"
        private const val KEY_NOTIFICATION_LEAD_DAYS = "festival_notification_lead_days"
        private const val KEY_REGIONAL_ONLY_ALERTS = "festival_regional_only_alerts"
        private const val KEY_NOTIFICATION_RELIGIONS = "festival_notification_religions"
        private const val KEY_NOTIFICATION_HOUR = "festival_notification_hour"
        private const val KEY_NOTIFICATION_MINUTE = "festival_notification_minute"
        private const val KEY_NOTIFICATION_SIGNIFICANCES = "festival_notification_significances"
        private const val KEY_MUTED_HOLIDAY_ALERT_KEYS = "festival_muted_alert_keys"
        private const val KEY_NOTIFIED_FESTIVAL_KEYS = "notified_festival_keys"
        private const val KEY_NOTIFIED_EVENT_KEYS = "notified_personal_event_keys"
        private const val KEY_EVENTS_JSON = "guest_events_json"
        private const val KEY_CACHED_SYNCED_EVENTS_JSON = "cached_synced_events_json"
        private const val KEY_SELECTED_PANJIKAS_JSON = "selected_panjikas_by_lang_json"
        private const val KEY_ULTRA_HD_4K_ENABLED = "ultra_hd_4k_enabled"
        private const val KEY_USER_RASHI_INDEX = "user_rashi_index"
        private const val KEY_USER_NAKSHATRA_INDEX = "user_nakshatra_index"
        private const val KEY_CHECKED_SAMAGRI_IDS = "checked_puja_samagri_ids"
        private const val KEY_DAILY_PANCHANG_NOTIFICATIONS_ENABLED = "daily_panchang_notifications_enabled"
        private const val KEY_DAILY_PANCHANG_NOTIFICATION_HOUR = "daily_panchang_notification_hour"
        private const val KEY_LAST_NOTIFIED_PANCHANG_DATE_ISO = "last_notified_panchang_date_iso"
        private const val KEY_MUHURAT_NOTIFICATIONS_ENABLED = "muhurat_notifications_enabled"
        private const val KEY_MUHURAT_NOTIFICATION_LEAD_DAYS = "muhurat_notification_lead_days"
        private const val KEY_MUHURAT_INCLUDE_DAILY_WINDOWS = "muhurat_include_daily_windows"
        private const val KEY_MUHURAT_ALERT_CEREMONIES = "muhurat_alert_ceremonies"
        private const val KEY_NOTIFIED_MUHURAT_KEYS = "notified_muhurat_keys"
        private const val KEY_AUSPICIOUS_PUSH_WINDOWS = "auspicious_push_windows"
        private const val KEY_AUSPICIOUS_PUSH_LEAD_MINUTES = "auspicious_push_lead_minutes"
        private const val KEY_FCM_PUSH_ENABLED = "fcm_push_enabled"
        private const val KEY_FCM_TOKEN = "fcm_registration_token"
        private const val KEY_FCM_SUBSCRIBED_TOPICS = "fcm_subscribed_topics"
        private const val KEY_LUNAR_ANNIVERSARIES_JSON = "lunar_anniversaries_json"
        private const val KEY_SANKALP_NAME = "sankalp_devotee_name"
        private const val KEY_SANKALP_GOTRA = "sankalp_gotra"
        private const val KEY_SANKALP_ISHTA = "sankalp_ishta_devata"
        private const val KEY_JAPA_BEAD_COUNT = "japamala_bead_count"
        private const val KEY_JAPA_MALAS_TODAY = "japamala_malas_today"
        private const val KEY_JAPA_TOTAL_MALAS = "japamala_total_malas"
        private const val KEY_JAPA_MANTRA_ID = "japamala_mantra_id"
        private const val KEY_JAPA_LAST_DATE_ISO = "japamala_last_date_iso"
        private const val KEY_FAVORITE_BABY_NAME_IDS = "favorite_baby_name_ids"
        private const val KEY_CHECKED_RECIPE_INGREDIENT_IDS = "checked_recipe_ingredient_ids"
        private const val KEY_NUMEROLOGY_DOB_YEAR = "numerology_dob_year"
        private const val KEY_NUMEROLOGY_DOB_MONTH = "numerology_dob_month"
        private const val KEY_NUMEROLOGY_DOB_DAY = "numerology_dob_day"
        private const val KEY_SAVED_KUNDLI_MATCHES_JSON = "saved_kundli_matches_json"
        private const val KEY_ALARM_DAILY_PANCHANG_ENABLED = "alarm_daily_panchang_enabled"
        private const val KEY_ALARM_DAILY_PANCHANG_HOUR = "alarm_daily_panchang_hour"
        private const val KEY_ALARM_DAILY_PANCHANG_MINUTE = "alarm_daily_panchang_minute"
        private const val KEY_ALARM_SUNRISE_ENABLED = "alarm_sunrise_enabled"
        private const val KEY_ALARM_SUNSET_ENABLED = "alarm_sunset_enabled"
        private const val KEY_ALARM_SUN_LEAD_MINUTES = "alarm_sun_lead_minutes"
        private const val KEY_ALARM_VRAT_ENABLED = "alarm_vrat_enabled"
        private const val KEY_ALARM_VRAT_EVENING_BEFORE = "alarm_vrat_evening_before"
        private const val KEY_ALARM_VRAT_EVENING_HOUR = "alarm_vrat_evening_hour"
        private const val KEY_ALARM_PRATAH_SANDHYA_ENABLED = "alarm_pratah_sandhya_enabled"
        private const val KEY_ALARM_MADHYAHNA_SANDHYA_ENABLED = "alarm_madhyahna_sandhya_enabled"
        private const val KEY_ALARM_SAYAM_SANDHYA_ENABLED = "alarm_sayam_sandhya_enabled"
        private const val KEY_ALARM_SANDHYA_LEAD_MINUTES = "alarm_sandhya_lead_minutes"
        private const val KEY_ALARM_EKADASHI_ENABLED = "alarm_ekadashi_enabled"
        private const val KEY_ALARM_EKADASHI_EVE_BEFORE = "alarm_ekadashi_eve_before"
        private const val KEY_ALARM_PRADOSHAM_ENABLED = "alarm_pradosham_enabled"
        private const val KEY_ALARM_PRADOSHAM_LEAD_MINUTES = "alarm_pradosham_lead_minutes"
        private const val KEY_PANCHAK_BHADRA_ALERTS_ENABLED = "panchak_bhadra_alerts_enabled"
        private const val KEY_CHECKED_TARPAN_STEP_IDS = "checked_tarpan_step_ids"
        private const val KEY_FESTIVAL_PLANS_JSON = "festival_budget_rsvp_plans_json"
        private const val KEY_QUIZ_CURRENT_STREAK = "panchang_quiz_current_streak"
        private const val KEY_QUIZ_BEST_STREAK = "panchang_quiz_best_streak"
        private const val KEY_QUIZ_TOTAL_XP = "panchang_quiz_total_xp"
        private const val KEY_QUIZ_TOTAL_Q = "panchang_quiz_total_q"
        private const val KEY_QUIZ_TOTAL_CORRECT = "panchang_quiz_total_correct"
        private const val KEY_QUIZ_LAST_COMPLETED_ISO = "panchang_quiz_last_completed_iso"
        private const val KEY_QUIZ_ACTIVE_ISO = "panchang_quiz_active_iso"
        private const val KEY_QUIZ_TODAY_ANSWERS_JSON = "panchang_quiz_today_answers_json"
        private val DATE_ISO_REGEX = Regex("^\\d{4}-\\d{2}-\\d{2}$")
    }
}
