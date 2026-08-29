package com.stealthnotes.ui.screens.vault

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.stealthnotes.StealthNotesApp
import com.stealthnotes.data.local.entity.HiddenAppEntity
import com.stealthnotes.data.local.entity.NoteEntity
import com.stealthnotes.data.repository.NoteRepository
import com.stealthnotes.data.repository.VaultRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import com.stealthnotes.data.repository.AppListCache

import com.stealthnotes.data.local.entity.DocumentEntity
import com.stealthnotes.data.local.entity.MediaEntity

data class VaultUiState(
    val hiddenApps: List<HiddenAppEntity> = emptyList(),
    val lockedNotes: List<NoteEntity> = emptyList(),
    val allMedia: List<MediaEntity> = emptyList(),
    val allDocuments: List<DocumentEntity> = emptyList()
)

class VaultViewModel(
    private val vaultRepository: VaultRepository,
    private val noteRepository: NoteRepository
) : ViewModel() {

    val uiState: StateFlow<VaultUiState> = combine(
        vaultRepository.hiddenApps,
        noteRepository.lockedNotes,
        StealthNotesApp.database.mediaDao().getAllMedia(),
        StealthNotesApp.database.documentDao().getAllDocuments()
    ) { apps, notes, media, docs ->
        VaultUiState(hiddenApps = apps, lockedNotes = notes, allMedia = media, allDocuments = docs)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), VaultUiState())

    init {
        // Preload app list cache for fast rendering later
        viewModelScope.launch {
            AppListCache.loadApps(StealthNotesApp.instance.applicationContext)
        }
    }

    fun removeHiddenApp(packageName: String) {
        viewModelScope.launch {
            vaultRepository.removeHiddenApp(packageName)
        }
    }

    fun saveHiddenApps(apps: List<HiddenAppEntity>) {
        viewModelScope.launch {
            vaultRepository.clearAllHiddenApps()
            vaultRepository.addHiddenApps(apps)
        }
    }

    fun launchApp(context: Context, packageName: String) {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName)
        if (launchIntent != null) {
            context.startActivity(launchIntent)
        }
    }

    fun deleteNote(note: NoteEntity) {
        viewModelScope.launch {
            noteRepository.deleteNote(note.id)
        }
    }

    fun unhideNote(note: NoteEntity) {
        viewModelScope.launch {
            // Move back to regular notes by saving with isLocked = false
            noteRepository.saveNote(note.copy(isLocked = false))
        }
    }
}

class VaultViewModelFactory : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (!modelClass.isAssignableFrom(VaultViewModel::class.java)) {
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
        @Suppress("UNCHECKED_CAST")
        return VaultViewModel(
            StealthNotesApp.vaultRepository,
            StealthNotesApp.noteRepository
        ) as T
    }
}
