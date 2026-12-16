# Micro-Services-Kotlin

Spring Boot + Kotlin Notes microservice backed by PostgreSQL and Spring Data JPA.

## Test Command

```powershell
$env:JAVA_HOME = 'C:\Users\Admin\.jdks\openjdk-27.0.1.1'
cd C:\Users\Admin\Documents\MicroServices\MicroServices
.\mvnw.cmd test
```

## MicroServices API Test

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

## Test Database Query

```powershell
& "C:\Program Files\PostgreSQL\19\bin\psql.exe" -h localhost -p 5432 -U postgres -d notesdb -c "SELECT * FROM notes;"
```
