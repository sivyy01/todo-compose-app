package com.example.todolist.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todolist.data.SettingsDataStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val dataStore: SettingsDataStore
) : ViewModel() {

    // Потоки настроек
    val themeMode = dataStore.themeModeFlow.stateIn(
        viewModelScope, SharingStarted.Lazily, "light"
    )

    val sortOrder = dataStore.sortOrderFlow.stateIn(
        viewModelScope, SharingStarted.Lazily, "date"
    )

    val viewType = dataStore.viewTypeFlow.stateIn(
        viewModelScope, SharingStarted.Lazily, "list"
    )

    // Функции для обновления настроек
    fun setTheme(mode: String) = viewModelScope.launch { dataStore.setThemeMode(mode) }
    fun setSort(order: String) = viewModelScope.launch { dataStore.setSortOrder(order) }
    fun setView(view: String) = viewModelScope.launch { dataStore.setViewType(view) }
}
