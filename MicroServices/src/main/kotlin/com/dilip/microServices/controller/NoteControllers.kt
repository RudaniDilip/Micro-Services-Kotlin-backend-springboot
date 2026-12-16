package com.dilip.microServices.controller

import com.dilip.microServices.model.Note
import com.dilip.microServices.service.NoteService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

data class NotePatchRequest(
    val title: String? = null,
    val content: String? = null
)

@RestController
@RequestMapping("/notes")
class NoteControllers(
    private val service: NoteService
) {

    @GetMapping
    fun getNotes(): List<Note> = service.getNotes()

    @GetMapping("/{id}")
    fun getNoteById(@PathVariable id: String): ResponseEntity<Note> =
        ResponseEntity.ok(service.getNoteById(id))

    @PostMapping
    fun addNote(@RequestBody note: Note): ResponseEntity<Note> =
        ResponseEntity.status(HttpStatus.CREATED).body(service.addNote(note))

    @PutMapping("/{id}")
    fun updateNote(@PathVariable id: String, @RequestBody note: Note): ResponseEntity<Note> =
        ResponseEntity.ok(service.updateNote(id, note))

    @PutMapping
    fun updateNote(@RequestBody note: Note): ResponseEntity<Note> =
        ResponseEntity.ok(service.updateNote(note))

    @PatchMapping("/{id}")
    fun patchNote(@PathVariable id: String, @RequestBody request: NotePatchRequest): ResponseEntity<Note> {
        val existing = service.getNoteById(id)
        val updated = existing.copy(
            title = request.title ?: existing.title,
            content = request.content ?: existing.content
        )
        return ResponseEntity.ok(service.updateNote(id, updated))
    }

    @DeleteMapping("/{id}")
    fun deleteNote(@PathVariable id: String): ResponseEntity<Void> {
        service.deleteNote(id)
        return ResponseEntity.noContent().build()
    }

    @DeleteMapping
    fun deleteNote(@RequestBody note: Note): ResponseEntity<Void> {
        service.deleteNote(note)
        return ResponseEntity.noContent().build()
    }

    @ExceptionHandler(NoSuchElementException::class)
    fun handleNotFound(ex: NoSuchElementException): ResponseEntity<String> =
        ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.message)

    @ExceptionHandler(IllegalArgumentException::class)
    fun handleBadRequest(ex: IllegalArgumentException): ResponseEntity<String> =
        ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.message)
}