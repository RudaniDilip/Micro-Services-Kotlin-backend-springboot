package com.dilip.microServices.dataSource

import com.dilip.microServices.model.Note
import org.springframework.stereotype.Repository

@Repository
class NoteRepositoryIml(
    private val jpaRepository: NoteJpaRepository
) : NoteRepository {

    override fun getNotes(): List<Note> {
        return jpaRepository.findAll()
    }

    override fun getNoteById(id: String): Note {
        return jpaRepository.findById(id)
            .orElseThrow { NoSuchElementException("Note not found with id: $id") }
    }

    override fun addNote(note: Note): Note {
        if (jpaRepository.existsById(note.id)) {
            throw IllegalArgumentException("Note already exists with id: ${note.id}")
        }
        return jpaRepository.save(note)
    }

    override fun deleteNote(id: String) {
        if (!jpaRepository.existsById(id)) {
            throw NoSuchElementException("Note not found with id: $id")
        }
        jpaRepository.deleteById(id)
    }

    override fun deleteNote(note: Note) {
        deleteNote(note.id)
    }

    override fun updateNote(note: Note): Note {
        if (!jpaRepository.existsById(note.id)) {
            throw NoSuchElementException("Note not found with id: ${note.id}")
        }
        return jpaRepository.save(note)
    }
}