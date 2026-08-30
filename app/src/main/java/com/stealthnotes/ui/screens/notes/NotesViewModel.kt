package com.stealthnotes.ui.screens.notes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.stealthnotes.StealthNotesApp
import com.stealthnotes.data.local.entity.NoteEntity
import com.stealthnotes.data.preferences.AppPreferences
import com.stealthnotes.data.preferences.SecurityPreferences
import com.stealthnotes.data.repository.NoteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class NotesUiState(
    val isLoading: Boolean = true,
    val notes: List<NoteEntity> = emptyList(),
    val searchQuery: String = "",
    val isSearchActive: Boolean = false,
    val isVaultSetup: Boolean = false,
    val isNotesLockEnabled: Boolean = false,
    val isLocked: Boolean = true,
    val showPasswordDialog: Boolean = false,
    val isBiometricEnabled: Boolean = false,
    val sortOrder: Int = 0,
    val previewLength: Int = 1,
    val showCreationDate: Boolean = false,
    val showModifiedDate: Boolean = true
)

private data class SearchState(val query: String, val isActive: Boolean, val isLocked: Boolean)
private data class SecurityState(val isVaultSetup: Boolean, val isNotesLockEnabled: Boolean, val isBiometricEnabled: Boolean)
private data class AppPrefsState(val sortOrder: Int, val previewLength: Int, val showCreationDate: Boolean, val showModifiedDate: Boolean)

class NotesViewModel(
    private val noteRepository: NoteRepository,
    private val securityPreferences: SecurityPreferences,
    private val appPreferences: AppPreferences
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _isSearchActive = MutableStateFlow(false)
    private val _isLocked = MutableStateFlow(true)

    val uiState: StateFlow<NotesUiState> = combine(
        noteRepository.regularNotes,
        combine(_searchQuery, _isSearchActive, _isLocked) { query, isSearchActive, isLocked -> 
            SearchState(query, isSearchActive, isLocked)
        },
        combine(
            securityPreferences.isVaultSetupFlow,
            securityPreferences.isNotesLockEnabledFlow,
            securityPreferences.isBiometricEnabledFlow
        ) { isVaultSetup, isNotesLockEnabled, isBiometricEnabled ->
            SecurityState(isVaultSetup, isNotesLockEnabled, isBiometricEnabled)
        },
        combine(
            appPreferences.sortOrderFlow,
            appPreferences.previewLenFlow,
            appPreferences.showCreatedFlow,
            appPreferences.showModifiedFlow
        ) { sort, preview, showCreated, showModified ->
            AppPrefsState(sort, preview, showCreated, showModified)
        }
    ) { notes, searchState, securityState, appPrefs ->
        val query = searchState.query
        val isSearchActive = searchState.isActive
        val isLocked = searchState.isLocked
        
        val isVaultSetup = securityState.isVaultSetup
        val isNotesLockEnabled = securityState.isNotesLockEnabled
        val isBiometricEnabled = securityState.isBiometricEnabled
        
        val sortOrder = appPrefs.sortOrder
        val previewLength = appPrefs.previewLength
        val showCreationDate = appPrefs.showCreationDate
        val showModifiedDate = appPrefs.showModifiedDate

        val filteredNotes = if (query.isEmpty()) {
            notes
        } else {
            notes.filter { it.title.contains(query, ignoreCase = true) || it.content.contains(query, ignoreCase = true) }
        }

        val sortedNotes = if (sortOrder == 1) {
            filteredNotes.sortedBy { it.title }
        } else {
            // sortOrder 0 = Date Created (Newest First)
            filteredNotes.sortedByDescending { it.createdAt }
        }

        NotesUiState(
            isLoading = false,
            notes = sortedNotes,
            searchQuery = query,
            isSearchActive = isSearchActive,
            isVaultSetup = isVaultSetup,
            isNotesLockEnabled = isNotesLockEnabled,
            isLocked = if (isNotesLockEnabled) isLocked else false,
            isBiometricEnabled = isBiometricEnabled,
            sortOrder = sortOrder,
            previewLength = previewLength,
            showCreationDate = showCreationDate,
            showModifiedDate = showModifiedDate
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), NotesUiState())

    init {
        viewModelScope.launch {
            if (!securityPreferences.isNotesLockEnabled()) {
                _isLocked.value = false
            }
            
            if (securityPreferences.isFirstLaunch()) {
                addSampleNotes()
                securityPreferences.setFirstLaunchComplete()
            }
        }
    }
    
    private suspend fun addSampleNotes() {
        val now = System.currentTimeMillis()
        val guideContent = """
            * Go to settings
            * Triple tap the word "Settings"
            * Secret Vault settings opens
            * Set password and security
            * Secret Vault opens

            **To open vault from home:**
            * Open new note
            * Type password
            * Hit save

            🔴 DELETE THIS NOTE IMMEDIATELY.
        """.trimIndent()
        
        val samples = listOf(
            NoteEntity(title = "User Guide", content = guideContent, tags = "Onboarding", createdAt = now + 1000, updatedAt = now + 1000),
            NoteEntity(title = "Shopping List", content = "", tags = "Personal", createdAt = now, updatedAt = now),
            NoteEntity(title = "Daily Tasks", content = "", tags = "Todo", createdAt = now - 1000, updatedAt = now - 1000),
            NoteEntity(title = "Meeting Notes", content = "", tags = "Work", createdAt = now - 2000, updatedAt = now - 2000),
            NoteEntity(title = "Ideas", content = "", tags = "Ideas", createdAt = now - 3000, updatedAt = now - 3000)
        )
        samples.forEach { noteRepository.saveNote(it) }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun toggleSearch() {
        _isSearchActive.update { !it }
        if (!_isSearchActive.value) {
            _searchQuery.value = ""
        }
    }

    fun deleteNote(id: Long) {
        viewModelScope.launch {
            noteRepository.deleteNote(id)
        }
    }

    suspend fun checkPasswordForVault(input: String): Boolean {
        return securityPreferences.verifyPassword(input)
    }

    suspend fun unlockApp(pin: String): Boolean {
        val isValid = securityPreferences.verifyPassword(pin)
        if (isValid) {
            _isLocked.value = false
        }
        return isValid
    }
    
    fun unlockWithBiometrics() {
        _isLocked.value = false
    }

    fun saveNote(id: Long, title: String, content: String, tags: String = "", isLocked: Boolean = false) {
        viewModelScope.launch {
            if (id == -1L) {
                noteRepository.saveNote(
                    NoteEntity(title = title, content = content, tags = tags, isLocked = isLocked, updatedAt = System.currentTimeMillis())
                )
            } else {
                noteRepository.updateNote(
                    NoteEntity(id = id, title = title, content = content, tags = tags, isLocked = isLocked, updatedAt = System.currentTimeMillis())
                )
            }
        }
    }
}

class NotesViewModelFactory : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (!modelClass.isAssignableFrom(NotesViewModel::class.java)) {
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
        @Suppress("UNCHECKED_CAST")
        return NotesViewModel(
            StealthNotesApp.noteRepository,
            StealthNotesApp.securityPreferences,
            StealthNotesApp.appPreferences
        ) as T
    }
}
