package com.stealthnotes.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.stealthnotes.StealthNotesApp
import com.stealthnotes.data.preferences.AppPreferences
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class NotesSettingsUiState(
    val theme: Int = 0,           // 0=System, 1=Light, 2=Dark
    val textSize: Int = 1,         // 0=Small,  1=Medium, 2=Large
    val sortOrder: Int = 0,        // 0=Date Modified, 1=Title, 2=Date Created
    val previewLength: Int = 1,    // 0=Short, 1=Medium, 2=Full
    val showCreationDate: Boolean = false,
    val showModifiedDate: Boolean = true
)

class NotesSettingsViewModel(
    private val appPreferences: AppPreferences
) : ViewModel() {

    val uiState: StateFlow<NotesSettingsUiState> = combine(
        appPreferences.themeFlow,
        appPreferences.textSizeFlow,
        appPreferences.sortOrderFlow,
        appPreferences.previewLenFlow,
        appPreferences.showCreatedFlow,
        appPreferences.showModifiedFlow
    ) { values ->
        NotesSettingsUiState(
            theme            = values[0] as Int,
            textSize         = values[1] as Int,
            sortOrder        = values[2] as Int,
            previewLength    = values[3] as Int,
            showCreationDate = values[4] as Boolean,
            showModifiedDate = values[5] as Boolean
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), NotesSettingsUiState())

    fun setTheme(theme: Int)           { viewModelScope.launch { appPreferences.setTheme(theme) } }
    fun setTextSize(size: Int)         { viewModelScope.launch { appPreferences.setTextSize(size) } }
    fun setSortOrder(order: Int)       { viewModelScope.launch { appPreferences.setSortOrder(order) } }
    fun setPreviewLength(len: Int)     { viewModelScope.launch { appPreferences.setPreviewLen(len) } }
    fun setShowCreationDate(v: Boolean){ viewModelScope.launch { appPreferences.setShowCreated(v) } }
    fun setShowModifiedDate(v: Boolean){ viewModelScope.launch { appPreferences.setShowModified(v) } }
}

class NotesSettingsViewModelFactory : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (!modelClass.isAssignableFrom(NotesSettingsViewModel::class.java)) {
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
        @Suppress("UNCHECKED_CAST")
        return NotesSettingsViewModel(StealthNotesApp.appPreferences) as T
    }
}
