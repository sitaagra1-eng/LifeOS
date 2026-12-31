package com.lifeos.app

import kotlinx.coroutines.flow.Flow

class NoteRepository(
    private val noteDao: NoteDao
) {

    val allNotes: Flow<List<NoteEntity>> =
        noteDao.getAllNotes()

    val favoriteNotes: Flow<List<NoteEntity>> =
        noteDao.getFavoriteNotes()

    suspend fun insert(note: NoteEntity) {
        noteDao.insertNote(note)
    }

    suspend fun update(note: NoteEntity) {
        noteDao.updateNote(
            note.copy(updatedAt = System.currentTimeMillis())
        )
    }

    suspend fun delete(note: NoteEntity) {
        noteDao.deleteNote(note)
    }

    suspend fun deleteAll() {
        noteDao.deleteAllNotes()
    }
}