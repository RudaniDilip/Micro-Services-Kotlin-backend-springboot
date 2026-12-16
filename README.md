# Micro-Services-Kotlin

A demo **Notes Microservice** built with **Kotlin** and **Spring Boot**, providing full RESTful CRUD APIs (`GET`, `POST`, `PUT`, `PATCH`, `DELETE`) backed by **PostgreSQL** via **Spring Data JPA**. On startup, it automatically creates the `notes` table and seeds two sample notes when the database is empty.

---

## Tech Stack & Languages

| Category | Technology |
| :--- | :--- |
| **Language** | Kotlin `2.4.21` (JVM target Java `17`) |
| **Framework** | Spring Boot `4.2.0` (Spring WebMVC, Spring Data JPA / Hibernate) |
| **Database** | PostgreSQL (runtime persistence), H2 in-memory DB (`MODE=PostgreSQL` for tests) |
| **Serialization** | Jackson Kotlin Module (`jackson-module-kotlin`) |
| **Build Tool** | Maven Wrapper (`mvnw` / `mvnw.cmd`) |
| **Testing** | JUnit 5 (`kotlin-test-junit5`), Spring `MockMvc` |

---

## Important Files

| File | Purpose |
| :--- | :--- |
| `MicroServices/pom.xml` | Maven dependencies (WebMVC, Data JPA, PostgreSQL, H2, Kotlin Spring & JPA compiler plugins). |
| `MicroServices/src/main/kotlin/com/dilip/microServices/MicroServicesApplication.kt` | Spring Boot application entry point (`@SpringBootApplication`). |
| `MicroServices/src/main/kotlin/com/dilip/microServices/model/Note.kt` | JPA `@Entity` mapped to the `notes` table (`id`, `title`, `content`). |
| `MicroServices/src/main/kotlin/com/dilip/microServices/controller/NoteControllers.kt` | REST controller exposing `/notes` CRUD endpoints and exception handlers (`404` / `400`). |
| `MicroServices/src/main/kotlin/com/dilip/microServices/service/NoteService.kt` | `@Service` layer with `@Transactional` boundaries delegating to `NoteRepository`. |
| `MicroServices/src/main/kotlin/com/dilip/microServices/dataSource/NoteRepository.kt` | Domain repository interface for note operations. |
| `MicroServices/src/main/kotlin/com/dilip/microServices/dataSource/NoteRepositoryIml.kt` | `@Repository` implementation bridging `NoteRepository` to Spring Data JPA. |
| `MicroServices/src/main/kotlin/com/dilip/microServices/dataSource/NoteJpaRepository.kt` | `JpaRepository<Note, String>` interface for PostgreSQL CRUD queries. |
| `MicroServices/src/main/kotlin/com/dilip/microServices/dataSource/NoteDataInitializer.kt` | `CommandLineRunner` that prefills two sample notes when `notes` is empty. |
| `MicroServices/src/main/resources/application.properties` | Server port (`8081`) and PostgreSQL / Hibernate configuration (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`). |
| `MicroServices/src/test/kotlin/com/dilip/microServices/controller/NoteControllersTest.kt` | `MockMvc` integration tests covering all CRUD endpoints and error responses. |
| `MicroServices/src/test/resources/application.properties` | H2 in-memory test database configuration. |

---

## API Endpoints (`/notes`)

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/notes` | Get all notes |
| `GET` | `/notes/{id}` | Get a single note by `id` |
| `POST` | `/notes` | Create a new note (`201 Created`; generates UUID if `id` is omitted) |
| `PUT` | `/notes/{id}` / `/notes` | Full update of an existing note |
| `PATCH` | `/notes/{id}` | Partial update of `title` and/or `content` |
| `DELETE` | `/notes/{id}` / `/notes` | Delete a note (`204 No Content`) |

---

## Running & Testing

### 1. Run Automated Tests (H2 In-Memory DB)

```powershell
$env:JAVA_HOME = 'C:\Users\Admin\.jdks\openjdk-27.0.1.1'
cd C:\Users\Admin\Documents\MicroServices\MicroServices
.\mvnw.cmd test
```

### 2. Run the App with PostgreSQL

Ensure PostgreSQL is running with a `notesdb` database (default config uses `localhost:5432`, user `postgres`, password `123456`, or override via `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, and `SERVER_PORT`):

```powershell
$env:JAVA_HOME = 'C:\Users\Admin\.jdks\openjdk-27.0.1.1'
cd C:\Users\Admin\Documents\MicroServices\MicroServices
.\mvnw.cmd spring-boot:run
```

### 3. Test Live API Endpoints (`http://localhost:8081/notes`)

```powershell
$base = "http://localhost:8081/notes"

# 1. Get all notes (starts with the 2 prefilled notes)
Invoke-RestMethod -Uri $base -Method Get

# 2. Add a new note (POST)
$note = Invoke-RestMethod -Uri $base -Method Post -ContentType "application/json" -Body '{"title":"Demo Note","content":"Hello Postgres"}'
$id = $note.id

# 3. Get single note by ID (GET)
Invoke-RestMethod -Uri "$base/$id" -Method Get

# 4. Full update (PUT)
Invoke-RestMethod -Uri "$base/$id" -Method Put -ContentType "application/json" -Body '{"title":"Updated Note","content":"Replaced content"}'

# 5. Partial update / edit (PATCH)
Invoke-RestMethod -Uri "$base/$id" -Method Patch -ContentType "application/json" -Body '{"content":"Edited only content"}'

# 6. Delete note (DELETE)
Invoke-WebRequest -Uri "$base/$id" -Method Delete -UseBasicParsing
```

### 4. Inspect PostgreSQL Data

```powershell
& "C:\Program Files\PostgreSQL\19\bin\psql.exe" -h localhost -p 5432 -U postgres -d notesdb -c "SELECT * FROM notes;"
```
