package com.dilip.microServices.service

import com.dilip.microServices.dataSource.NoteRepository
import com.dilip.microServices.model.Note
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional
class NoteService(
    private val repository: NoteRepository
) {

    @Transactional(readOnly = true)
    fun getNotes(): List<Note> = repository.getNotes()

    @Transactional(readOnly = true)
    fun getNoteById(id: String): Note = repository.getNoteById(id)

    fun addNote(note: Note): Note = repository.addNote(note)

    fun deleteNote(id: String) = repository.deleteNote(id)

    fun deleteNote(note: Note) = repository.deleteNote(note)

    fun updateNote(note: Note): Note = repository.updateNote(note)

    fun updateNote(id: String, note: Note): Note = repository.updateNote(note.copy(id = id))
}