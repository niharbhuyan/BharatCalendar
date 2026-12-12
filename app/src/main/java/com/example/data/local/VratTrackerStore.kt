package com.example.data.local

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class VratTrackerPrefsState(
    val completedVratKeys: Set<String> = emptySet(),
    val checkedRitualSteps: Set<String> = emptySet(),
    val autoSyncRemindersEnabled: Boolean = true,
    val yearlyTargetCount: Int = 24
)

/**
 * Local persistent store tracking completed Vrat observances, yearly streaks, and ritual check-ins.
 */
class VratTrackerStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _stateFlow = MutableStateFlow(readState())
    val stateFlow: StateFlow<VratTrackerPrefsState> = _stateFlow.asStateFlow()

    fun currentState(): VratTrackerPrefsState = _stateFlow.value

    fun toggleVratCompleted(trackerKey: String): VratTrackerPrefsState {
        val current = prefs.getStringSet(KEY_COMPLETED_VRATS, emptySet())?.toMutableSet() ?: mutableSetOf()
        if (trackerKey in current) {
            current.remove(trackerKey)
        } else {
            current.add(trackerKey)
        }
        prefs.edit().putStringSet(KEY_COMPLETED_VRATS, current).apply()
        return refreshFlow()
    }

    fun toggleRitualStep(vratTrackerKey: String, stepIndex: Int): VratTrackerPrefsState {
        val stepKey = "${vratTrackerKey}#$stepIndex"
        val current = prefs.getStringSet(KEY_RITUAL_STEPS, emptySet())?.toMutableSet() ?: mutableSetOf()
        if (stepKey in current) {
            current.remove(stepKey)
        } else {
            current.add(stepKey)
        }
        prefs.edit().putStringSet(KEY_RITUAL_STEPS, current).apply()
        return refreshFlow()
    }

    fun setAutoSyncReminders(enabled: Boolean): VratTrackerPrefsState {
        prefs.edit().putBoolean(KEY_AUTO_SYNC_REMINDERS, enabled).apply()
        return refreshFlow()
    }

    private fun refreshFlow(): VratTrackerPrefsState {
        val next = readState()
        _stateFlow.value = next
        return next
    }

    private fun readState(): VratTrackerPrefsState = VratTrackerPrefsState(
        completedVratKeys = prefs.getStringSet(KEY_COMPLETED_VRATS, emptySet())?.toSet().orEmpty(),
        checkedRitualSteps = prefs.getStringSet(KEY_RITUAL_STEPS, emptySet())?.toSet().orEmpty(),
        autoSyncRemindersEnabled = prefs.getBoolean(KEY_AUTO_SYNC_REMINDERS, true),
        yearlyTargetCount = prefs.getInt(KEY_YEARLY_TARGET, 24)
    )

    companion object {
        private const val PREFS_NAME = "bharat_vrat_tracker_prefs"
        private const val KEY_COMPLETED_VRATS = "completed_vrats"
        private const val KEY_RITUAL_STEPS = "checked_ritual_steps"
        private const val KEY_AUTO_SYNC_REMINDERS = "auto_sync_vrat_reminders"
        private const val KEY_YEARLY_TARGET = "yearly_target_count"
    }
}
