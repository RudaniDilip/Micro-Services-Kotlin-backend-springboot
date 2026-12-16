package com.dilip.microServices.dataSource

import com.dilip.microServices.model.Note

interface NoteRepository {

    fun getNotes(): List<Note>

    fun getNoteById(id: String): Note

    fun addNote(note: Note): Note

    fun deleteNote(id: String)

    fun deleteNote(note: Note)

    fun updateNote(note: Note): Note
}