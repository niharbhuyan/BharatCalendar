package com.example.data.features

import android.content.Context
import android.content.SharedPreferences

/**
 * Persists user preferences and auto-update telemetry for the Smart Lifestyle Suite
 * (hydration, checked grocery/samagri items, diaspora hub, auto-sync timestamp, rangoli settings).
 */
class SmartSuiteAutoStore(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(todayDateIso: String): SmartSuiteAutoConfig {
        val savedHydrationDate = prefs.getString(KEY_HYDRATION_DATE, "").orEmpty()
        val hydration = if (savedHydrationDate == todayDateIso) {
            prefs.getInt(KEY_HYDRATION_COUNT, 0)
        } else {
            0 // Auto-resets hydration tracker daily at midnight
        }
        val styleName = prefs.getString(KEY_RANGOLI_STYLE, RangoliPatternStyle.LOTUS_MANDALA.name)
        val paletteName = prefs.getString(KEY_RANGOLI_PALETTE, RangoliPalettePreset.MARIGOLD.name)
        val detectedHub = DiasporaSolarCalculator.detectMatchingHub().id
        val autoTz = prefs.getBoolean(KEY_AUTO_DETECT_TZ, true)
        val savedHub = prefs.getString(KEY_DIASPORA_HUB_ID, detectedHub).orEmpty()
        val effectiveHub = if (autoTz) detectedHub else savedHub.ifBlank { detectedHub }

        return SmartSuiteAutoConfig(
            autoUpdateEnabled = prefs.getBoolean(KEY_AUTO_UPDATE_ENABLED, true),
            autoDetectTimeZone = autoTz,
            selectedDiasporaHubId = effectiveHub,
            morningBriefingHour = prefs.getInt(KEY_BRIEFING_HOUR, 7).coerceIn(4, 11),
            lastAutoSyncEpochMs = prefs.getLong(KEY_LAST_AUTO_SYNC_MS, 0L),
            hydrationGlassesToday = hydration,
            hydrationDateIso = todayDateIso,
            checkedGroceryItems = prefs.getStringSet(KEY_CHECKED_GROCERY, emptySet())?.toSet().orEmpty(),
            checkedSamagriItems = prefs.getStringSet(KEY_CHECKED_SAMAGRI, emptySet())?.toSet().orEmpty(),
            rangoliStyle = runCatching { RangoliPatternStyle.valueOf(styleName ?: "") }
                .getOrDefault(RangoliPatternStyle.LOTUS_MANDALA),
            rangoliPalette = runCatching { RangoliPalettePreset.valueOf(paletteName ?: "") }
                .getOrDefault(RangoliPalettePreset.MARIGOLD),
            rangoliPetals = prefs.getInt(KEY_RANGOLI_PETALS, 10).coerceIn(6, 16),
            rangoliStencilMode = prefs.getBoolean(KEY_RANGOLI_STENCIL, false)
        )
    }

    fun save(config: SmartSuiteAutoConfig) {
        prefs.edit()
            .putBoolean(KEY_AUTO_UPDATE_ENABLED, config.autoUpdateEnabled)
            .putBoolean(KEY_AUTO_DETECT_TZ, config.autoDetectTimeZone)
            .putString(KEY_DIASPORA_HUB_ID, config.selectedDiasporaHubId)
            .putInt(KEY_BRIEFING_HOUR, config.morningBriefingHour)
            .putLong(KEY_LAST_AUTO_SYNC_MS, config.lastAutoSyncEpochMs)
            .putInt(KEY_HYDRATION_COUNT, config.hydrationGlassesToday)
            .putString(KEY_HYDRATION_DATE, config.hydrationDateIso)
            .putStringSet(KEY_CHECKED_GROCERY, config.checkedGroceryItems)
            .putStringSet(KEY_CHECKED_SAMAGRI, config.checkedSamagriItems)
            .putString(KEY_RANGOLI_STYLE, config.rangoliStyle.name)
            .putString(KEY_RANGOLI_PALETTE, config.rangoliPalette.name)
            .putInt(KEY_RANGOLI_PETALS, config.rangoliPetals)
            .putBoolean(KEY_RANGOLI_STENCIL, config.rangoliStencilMode)
            .apply()
    }

    companion object {
        private const val PREFS_NAME = "bharat_smart_suite_auto_prefs"
        private const val KEY_AUTO_UPDATE_ENABLED = "auto_update_enabled"
        private const val KEY_AUTO_DETECT_TZ = "auto_detect_tz"
        private const val KEY_DIASPORA_HUB_ID = "diaspora_hub_id"
        private const val KEY_BRIEFING_HOUR = "briefing_hour"
        private const val KEY_LAST_AUTO_SYNC_MS = "last_auto_sync_ms"
        private const val KEY_HYDRATION_COUNT = "hydration_count"
        private const val KEY_HYDRATION_DATE = "hydration_date"
        private const val KEY_CHECKED_GROCERY = "checked_grocery"
        private const val KEY_CHECKED_SAMAGRI = "checked_samagri"
        private const val KEY_RANGOLI_STYLE = "rangoli_style"
        private const val KEY_RANGOLI_PALETTE = "rangoli_palette"
        private const val KEY_RANGOLI_PETALS = "rangoli_petals"
        private const val KEY_RANGOLI_STENCIL = "rangoli_stencil"
    }
}
