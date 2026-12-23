package com.waraq.notes.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class NoteRepository(private val noteDao: NoteDao) {

    val notes: Flow<List<Note>> = noteDao.observeAllNotes().map { list ->
        list.map { it.toDomain() }
    }

    suspend fun seedIfEmpty() {
        if (noteDao.countNotes() == 0) {
            noteDao.upsertAll(SampleData.initialNotes().map { it.toEntity() })
        }
    }

    suspend fun saveNote(note: Note) {
        noteDao.upsert(note.toEntity())
    }

    suspend fun deleteNote(id: String) {
        noteDao.deleteById(id)
    }
}
