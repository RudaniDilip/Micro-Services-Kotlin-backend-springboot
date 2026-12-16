package com.dilip.microServices.controller

import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.annotation.DirtiesContext
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import org.springframework.web.context.WebApplicationContext

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class NoteControllersTest {

    @Autowired
    private lateinit var webApplicationContext: WebApplicationContext

    private lateinit var mockMvc: MockMvc

    @BeforeEach
    fun setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build()
    }

    @Test
    fun `GET notes returns prefilled notes initially and includes newly created notes`() {
        mockMvc.perform(get("/notes"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$[0].title").value("Welcome Note"))
            .andExpect(jsonPath("$[1].title").value("Quick Tasks"))

        mockMvc.perform(
            post("/notes")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"id":"note-init","title":"title","content":"content"}""")
        ).andExpect(status().isCreated)

        mockMvc.perform(get("/notes"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.length()").value(3))
            .andExpect(jsonPath("$[2].id").value("note-init"))
            .andExpect(jsonPath("$[2].title").value("title"))
            .andExpect(jsonPath("$[2].content").value("content"))
    }

    @Test
    fun `POST notes adds a new note and GET by id returns it`() {
        mockMvc.perform(
            post("/notes")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"id":"note-1","title":"First","content":"Body"}""")
        )
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.id").value("note-1"))
            .andExpect(jsonPath("$.title").value("First"))
            .andExpect(jsonPath("$.content").value("Body"))

        mockMvc.perform(get("/notes/note-1"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.title").value("First"))
            .andExpect(jsonPath("$.content").value("Body"))
    }

    @Test
    fun `POST notes generates id when omitted`() {
        mockMvc.perform(
            post("/notes")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"title":"Auto ID","content":"Generated"}""")
        )
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.id").isNotEmpty)
            .andExpect(jsonPath("$.title").value("Auto ID"))
    }

    @Test
    fun `POST duplicate id returns bad request`() {
        mockMvc.perform(
            post("/notes")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"id":"dup-1","title":"One","content":"Body"}""")
        ).andExpect(status().isCreated)

        mockMvc.perform(
            post("/notes")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"id":"dup-1","title":"Two","content":"Body 2"}""")
        ).andExpect(status().isBadRequest)
    }

    @Test
    fun `PUT notes by id updates existing note`() {
        mockMvc.perform(
            post("/notes")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"id":"note-2","title":"Old","content":"Old body"}""")
        ).andExpect(status().isCreated)

        mockMvc.perform(
            put("/notes/note-2")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"id":"note-2","title":"Updated","content":"New body"}""")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.id").value("note-2"))
            .andExpect(jsonPath("$.title").value("Updated"))
            .andExpect(jsonPath("$.content").value("New body"))

        mockMvc.perform(get("/notes/note-2"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.title").value("Updated"))
            .andExpect(jsonPath("$.content").value("New body"))
    }

    @Test
    fun `PUT notes without path id updates existing note`() {
        mockMvc.perform(
            post("/notes")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"id":"note-put","title":"Old","content":"Old body"}""")
        ).andExpect(status().isCreated)

        mockMvc.perform(
            put("/notes")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"id":"note-put","title":"Updated","content":"New body"}""")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.title").value("Updated"))
    }

    @Test
    fun `PATCH notes by id partially updates existing note`() {
        mockMvc.perform(
            post("/notes")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"id":"note-3","title":"Original","content":"Keep me"}""")
        ).andExpect(status().isCreated)

        mockMvc.perform(
            patch("/notes/note-3")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"title":"Patched Title"}""")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.title").value("Patched Title"))
            .andExpect(jsonPath("$.content").value("Keep me"))

        mockMvc.perform(get("/notes/note-3"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.title").value("Patched Title"))
            .andExpect(jsonPath("$.content").value("Keep me"))
    }

    @Test
    fun `DELETE notes by id removes note and returns 404 afterwards`() {
        mockMvc.perform(
            post("/notes")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"id":"note-4","title":"Delete me","content":"Bye"}""")
        ).andExpect(status().isCreated)

        mockMvc.perform(delete("/notes/note-4"))
            .andExpect(status().isNoContent)

        mockMvc.perform(get("/notes/note-4"))
            .andExpect(status().isNotFound)
    }

    @Test
    fun `DELETE notes with request body removes note`() {
        mockMvc.perform(
            post("/notes")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"id":"note-5","title":"Delete body","content":"Bye"}""")
        ).andExpect(status().isCreated)

        mockMvc.perform(
            delete("/notes")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"id":"note-5","title":"Delete body","content":"Bye"}""")
        ).andExpect(status().isNoContent)

        mockMvc.perform(get("/notes/note-5"))
            .andExpect(status().isNotFound)
    }

    @Test
    fun `GET PUT PATCH DELETE on missing note return 404`() {
        mockMvc.perform(get("/notes/missing"))
            .andExpect(status().isNotFound)

        mockMvc.perform(
            put("/notes/missing")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"title":"X","content":"Y"}""")
        ).andExpect(status().isNotFound)

        mockMvc.perform(
            patch("/notes/missing")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"title":"X"}""")
        ).andExpect(status().isNotFound)

        mockMvc.perform(delete("/notes/missing"))
            .andExpect(status().isNotFound)
    }
}
