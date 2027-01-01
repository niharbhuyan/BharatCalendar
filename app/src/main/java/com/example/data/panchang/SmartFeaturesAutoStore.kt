package com.example.data.panchang

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class SmartFeaturesAutoState(
    val lastSyncedDateIso: String = "",
    val personalDayScore: Int = 72,
    val personalDayVerdictLabel: String = "Shubh · Favorable Day",
    val panchakActive: Boolean = false,
    val panchakType: String = "No Panchak",
    val bhadraActive: Boolean = false,
    val recommendedAartiId: String = "ganesh_aarti",
    val recommendedAartiTitle: String = "Ganesh Aarti · Sukhkarta Dukhharta",
    val upcomingLunarTithiAlertIso: String = "",
    val upcomingLunarTithiSummary: String = "",
    val cautionHeadline: String = "Clear · No Panchak/Bhadra/Gandmool",
    val pitruPakshaSummary: String = "",
    val dailyQuizSyncedIso: String = ""
)

/**
 * Persists daily auto-updated insights from AppDailyAutoSyncWorker for Personalized Day Score
 * (Tarabala/Chandrabala/Panchak/Bhadra), daily recommended Aarti, Lunar Tithi alerts,
 * Panchak/Bhadra/Gandmool caution tracking, Pitru Paksha status, and Daily Quiz refreshes.
 */
class SmartFeaturesAutoStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val _state = MutableStateFlow(readState())
    val state: StateFlow<SmartFeaturesAutoState> = _state.asStateFlow()

    fun currentState(): SmartFeaturesAutoState = _state.value

    fun saveDailyAutoUpdate(
        dateIso: String,
        personalScoreReport: PersonalizedDayScoreReport,
        recommendedTrack: DevotionalAartiTrack,
        nextLunarAlertSummary: String = "",
        cautionHeadline: String = "Clear · No Panchak/Bhadra/Gandmool",
        pitruPakshaSummary: String = "",
        dailyQuizSyncedIso: String = dateIso
    ) {
        prefs.edit()
            .putString(KEY_LAST_DATE_ISO, dateIso)
            .putInt(KEY_PERSONAL_SCORE, personalScoreReport.score)
            .putString(KEY_PERSONAL_VERDICT, personalScoreReport.verdict.label)
            .putBoolean(KEY_PANCHAK_ACTIVE, personalScoreReport.panchak.isActive)
            .putString(KEY_PANCHAK_TYPE, personalScoreReport.panchak.panchakType)
            .putBoolean(KEY_BHADRA_ACTIVE, personalScoreReport.bhadra.isActive)
            .putString(KEY_AARTI_ID, recommendedTrack.id)
            .putString(KEY_AARTI_TITLE, recommendedTrack.title)
            .putString(KEY_LUNAR_SUMMARY, nextLunarAlertSummary)
            .putString(KEY_CAUTION_HEADLINE, cautionHeadline)
            .putString(KEY_PITRU_SUMMARY, pitruPakshaSummary)
            .putString(KEY_QUIZ_SYNCED_ISO, dailyQuizSyncedIso)
            .apply()
        _state.value = readState()
    }

    fun wasLunarAlertDispatchedToday(dateIso: String): Boolean =
        prefs.getString(KEY_LUNAR_ALERT_DATE_ISO, "") == dateIso

    fun markLunarAlertDispatched(dateIso: String) {
        prefs.edit().putString(KEY_LUNAR_ALERT_DATE_ISO, dateIso).apply()
        _state.value = readState()
    }

    fun wasCautionAlertDispatchedToday(dateIso: String): Boolean =
        prefs.getString(KEY_CAUTION_ALERT_DATE_ISO, "") == dateIso

    fun markCautionAlertDispatched(dateIso: String) {
        prefs.edit().putString(KEY_CAUTION_ALERT_DATE_ISO, dateIso).apply()
        _state.value = readState()
    }

    fun wasPitruAlertDispatchedToday(dateIso: String): Boolean =
        prefs.getString(KEY_PITRU_ALERT_DATE_ISO, "") == dateIso

    fun markPitruAlertDispatched(dateIso: String) {
        prefs.edit().putString(KEY_PITRU_ALERT_DATE_ISO, dateIso).apply()
        _state.value = readState()
    }

    private fun readState(): SmartFeaturesAutoState = SmartFeaturesAutoState(
        lastSyncedDateIso = prefs.getString(KEY_LAST_DATE_ISO, "").orEmpty(),
        personalDayScore = prefs.getInt(KEY_PERSONAL_SCORE, 72),
        personalDayVerdictLabel = prefs.getString(KEY_PERSONAL_VERDICT, "Shubh · Favorable Day").orEmpty(),
        panchakActive = prefs.getBoolean(KEY_PANCHAK_ACTIVE, false),
        panchakType = prefs.getString(KEY_PANCHAK_TYPE, "No Panchak").orEmpty(),
        bhadraActive = prefs.getBoolean(KEY_BHADRA_ACTIVE, false),
        recommendedAartiId = prefs.getString(KEY_AARTI_ID, "ganesh_aarti").orEmpty(),
        recommendedAartiTitle = prefs.getString(KEY_AARTI_TITLE, "Ganesh Aarti · Sukhkarta Dukhharta").orEmpty(),
        upcomingLunarTithiAlertIso = prefs.getString(KEY_LUNAR_ALERT_DATE_ISO, "").orEmpty(),
        upcomingLunarTithiSummary = prefs.getString(KEY_LUNAR_SUMMARY, "").orEmpty(),
        cautionHeadline = prefs.getString(KEY_CAUTION_HEADLINE, "Clear · No Panchak/Bhadra/Gandmool").orEmpty(),
        pitruPakshaSummary = prefs.getString(KEY_PITRU_SUMMARY, "").orEmpty(),
        dailyQuizSyncedIso = prefs.getString(KEY_QUIZ_SYNCED_ISO, "").orEmpty()
    )

    companion object {
        private const val PREFS_NAME = "bharat_smart_features_auto_prefs"
        private const val KEY_LAST_DATE_ISO = "smart_last_date_iso"
        private const val KEY_PERSONAL_SCORE = "smart_personal_score"
        private const val KEY_PERSONAL_VERDICT = "smart_personal_verdict"
        private const val KEY_PANCHAK_ACTIVE = "smart_panchak_active"
        private const val KEY_PANCHAK_TYPE = "smart_panchak_type"
        private const val KEY_BHADRA_ACTIVE = "smart_bhadra_active"
        private const val KEY_AARTI_ID = "smart_aarti_id"
        private const val KEY_AARTI_TITLE = "smart_aarti_title"
        private const val KEY_LUNAR_ALERT_DATE_ISO = "smart_lunar_alert_date_iso"
        private const val KEY_LUNAR_SUMMARY = "smart_lunar_summary"
        private const val KEY_CAUTION_HEADLINE = "smart_caution_headline"
        private const val KEY_CAUTION_ALERT_DATE_ISO = "smart_caution_alert_date_iso"
        private const val KEY_PITRU_SUMMARY = "smart_pitru_summary"
        private const val KEY_PITRU_ALERT_DATE_ISO = "smart_pitru_alert_date_iso"
        private const val KEY_QUIZ_SYNCED_ISO = "smart_quiz_synced_iso"
    }
}
