package com.stealthnotes.ui.screens.notes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.stealthnotes.StealthNotesApp
import com.stealthnotes.data.local.entity.NoteEntity
import com.stealthnotes.data.repository.NoteRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ImportNotesViewModel(
    private val noteRepository: NoteRepository
) : ViewModel() {

    val unlockedNotes: StateFlow<List<NoteEntity>> = noteRepository.regularNotes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun importNotes(noteIds: Set<Long>, onComplete: () -> Unit) {
        viewModelScope.launch {
            val notesToImport = unlockedNotes.value.filter { noteIds.contains(it.id) }
            notesToImport.forEach { note ->
                noteRepository.updateNote(note.copy(isLocked = true, updatedAt = System.currentTimeMillis()))
            }
            onComplete()
        }
    }
}

class ImportNotesViewModelFactory : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (!modelClass.isAssignableFrom(ImportNotesViewModel::class.java)) {
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
        @Suppress("UNCHECKED_CAST")
        return ImportNotesViewModel(StealthNotesApp.noteRepository) as T
    }
}
