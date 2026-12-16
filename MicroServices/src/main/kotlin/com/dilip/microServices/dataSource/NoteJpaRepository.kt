package com.dilip.microServices.dataSource

import com.dilip.microServices.model.Note
import org.springframework.data.jpa.repository.JpaRepository

interface NoteJpaRepository : JpaRepository<Note, String>
