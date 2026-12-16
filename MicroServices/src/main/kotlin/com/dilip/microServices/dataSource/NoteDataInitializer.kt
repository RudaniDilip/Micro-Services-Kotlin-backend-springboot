package com.dilip.microServices.dataSource

import com.dilip.microServices.model.Note
import org.springframework.boot.CommandLineRunner
import org.springframework.stereotype.Component

@Component
class NoteDataInitializer(
    private val jpaRepository: NoteJpaRepository
) : CommandLineRunner {

    override fun run(vararg args: String) {
        if (jpaRepository.count() == 0L) {
            jpaRepository.saveAll(
                listOf(
                    Note(
                        title = "Welcome Note",
                        content = "This is your first prefilled note in PostgreSQL."
                    ),
                    Note(
                        title = "Quick Tasks",
                        content = "Review API endpoints, test CRUD operations, and check database."
                    )
                )
            )
        }
    }
}
