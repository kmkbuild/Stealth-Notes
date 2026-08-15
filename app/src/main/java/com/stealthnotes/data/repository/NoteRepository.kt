package com.stealthnotes.data.repository

import com.stealthnotes.data.local.dao.NoteDao
import com.stealthnotes.data.local.entity.NoteEntity
import kotlinx.coroutines.flow.Flow

class NoteRepository(private val noteDao: NoteDao) {

    val regularNotes: Flow<List<NoteEntity>> = noteDao.getRegularNotes()
    val lockedNotes: Flow<List<NoteEntity>> = noteDao.getLockedNotes()

    fun searchNotes(query: String): Flow<List<NoteEntity>> {
        return noteDao.searchNotes(query)
    }

    suspend fun getNoteById(id: Long): NoteEntity? {
        return noteDao.getNoteById(id)
    }

    suspend fun saveNote(note: NoteEntity): Long {
        return noteDao.insertNote(note)
    }

    suspend fun updateNote(note: NoteEntity) {
        noteDao.updateNote(note)
    }

    suspend fun deleteNote(id: Long) {
        noteDao.deleteNoteById(id)
    }
}
