package com.gideongeny.scrollable.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

@Singleton
class UserPreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private val PREFERRED_CATEGORIES_KEY = stringPreferencesKey("preferred_categories")
        private val MOST_READ_CATEGORY_KEY = stringPreferencesKey("most_read_category")
        private val CATEGORY_COUNTS_KEY = stringPreferencesKey("category_read_counts")
        val THEME_MODE_KEY = stringPreferencesKey("theme_mode") // "auto", "light", "dark"
        val DYNAMIC_COLOR_KEY = booleanPreferencesKey("dynamic_color")
        private val HAS_SEEN_ONBOARDING_KEY = booleanPreferencesKey("has_seen_onboarding")
    }

    // Serialise category counts as "Cat1:3,Cat2:7" etc.
    private fun parseCounts(raw: String): Map<String, Int> {
        if (raw.isBlank()) return emptyMap()
        return raw.split(",").mapNotNull {
            val parts = it.split(":")
            if (parts.size == 2) parts[0] to (parts[1].toIntOrNull() ?: 0) else null
        }.toMap()
    }

    private fun serialiseCounts(counts: Map<String, Int>): String =
        counts.entries.joinToString(",") { "${it.key}:${it.value}" }

    /** Call whenever the user clicks an article in a given category */
    suspend fun recordCategoryRead(category: String) {
        context.dataStore.edit { prefs ->
            val existing = prefs[CATEGORY_COUNTS_KEY] ?: ""
            val counts = parseCounts(existing).toMutableMap()
            counts[category] = (counts[category] ?: 0) + 1
            prefs[CATEGORY_COUNTS_KEY] = serialiseCounts(counts)
            // Update the most-read category
            val topCategory = counts.maxByOrNull { it.value }?.key ?: category
            prefs[MOST_READ_CATEGORY_KEY] = topCategory
        }
    }

    /** Returns the user's algorithmically preferred category, defaulting to "General" */
    val preferredCategory: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[MOST_READ_CATEGORY_KEY] ?: "General"
    }

    /** Returns a ranked list of the top 3 categories by read count */
    val topCategories: Flow<List<String>> = context.dataStore.data.map { prefs ->
        val raw = prefs[CATEGORY_COUNTS_KEY] ?: ""
        parseCounts(raw)
            .entries
            .sortedByDescending { it.value }
            .take(3)
            .map { it.key }
            .ifEmpty { listOf("General") }
    }

    /** Returns the current theme mode: "auto", "light", or "dark" */
    val themeMode: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[THEME_MODE_KEY] ?: "auto"
    }

    /** Sets the theme mode */
    suspend fun setThemeMode(mode: String) {
        context.dataStore.edit { prefs ->
            prefs[THEME_MODE_KEY] = mode
        }
    }

    val dynamicColor: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[DYNAMIC_COLOR_KEY] ?: true // default to true (Material You on by default)
    }

    suspend fun setDynamicColor(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[DYNAMIC_COLOR_KEY] = enabled
        }
    }

    val hasSeenOnboarding: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[HAS_SEEN_ONBOARDING_KEY] ?: false
    }

    suspend fun setHasSeenOnboarding(seen: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[HAS_SEEN_ONBOARDING_KEY] = seen
        }
    }
}
