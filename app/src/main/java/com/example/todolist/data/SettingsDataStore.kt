package com.example.todolist.data

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

// Расширение Context для доступа к DataStore
val Context.dataStore by preferencesDataStore(name = "settings")

@Singleton
class SettingsDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {

    companion object {
        val THEME_MODE = stringPreferencesKey("theme_mode") // light / dark
        val SORT_ORDER = stringPreferencesKey("sort_order") // date / alphabet / category
        val VIEW_TYPE = stringPreferencesKey("view_type")   // list / card
    }

    // Потоки для чтения настроек
    val themeModeFlow: Flow<String> = context.dataStore.data
        .map { it[THEME_MODE] ?: "light" }

    val sortOrderFlow: Flow<String> = context.dataStore.data
        .map { it[SORT_ORDER] ?: "date" }

    val viewTypeFlow: Flow<String> = context.dataStore.data
        .map { it[VIEW_TYPE] ?: "list" }

    // Методы для записи настроек
    suspend fun setThemeMode(mode: String) {
        context.dataStore.edit { it[THEME_MODE] = mode }
    }

    suspend fun setSortOrder(order: String) {
        context.dataStore.edit { it[SORT_ORDER] = order }
    }

    suspend fun setViewType(viewType: String) {
        context.dataStore.edit { it[VIEW_TYPE] = viewType }
    }
}
