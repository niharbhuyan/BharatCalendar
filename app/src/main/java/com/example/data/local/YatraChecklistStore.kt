package com.example.data.local

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Local persistent store tracking packing checklist completion per pilgrimage guide.
 */
class YatraChecklistStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _checkedItemIds = MutableStateFlow(readCheckedIds())
    val checkedItemIds: StateFlow<Set<String>> = _checkedItemIds.asStateFlow()

    fun togglePackingItem(yatraId: String, itemIndex: Int): Set<String> {
        val itemKey = "${yatraId}_$itemIndex"
        val updated = prefs.getStringSet(KEY_CHECKED_ITEMS, emptySet())?.toMutableSet() ?: mutableSetOf()
        if (itemKey in updated) {
            updated.remove(itemKey)
        } else {
            updated.add(itemKey)
        }
        prefs.edit().putStringSet(KEY_CHECKED_ITEMS, updated).apply()
        val immutable = updated.toSet()
        _checkedItemIds.value = immutable
        return immutable
    }

    private fun readCheckedIds(): Set<String> =
        prefs.getStringSet(KEY_CHECKED_ITEMS, emptySet())?.toSet().orEmpty()

    companion object {
        private const val PREFS_NAME = "bharat_yatra_checklist_prefs"
        private const val KEY_CHECKED_ITEMS = "checked_yatra_packing_items"
    }
}
