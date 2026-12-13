# CampusMind: AI-Powered Academic Research Assistant

Java 25, Spring Boot 4.2 (MVC, Security, Data JPA), Thymeleaf, MySQL 8, Apache PDFBox, Groq AI API.

## 1. Install
- JDK 25 (check with `java -version`)
- MySQL Server 8, running
- Internet access (the Maven Wrapper downloads Maven and libraries on the first run)

## 2. Open the project
Extract `CampusMind.zip` (usually in `Downloads`). In IntelliJ IDEA or VS Code choose
**Open Folder** and select the `CampusMind` folder that contains `pom.xml`.

## 3. Database
The database `campusmind_db` and its tables are created automatically on first start.
To create them by hand, run `database/campusmind_db.sql` in MySQL Workbench.

Used the earlier version? Back up the database, start this version once, then (optionally)
run `database/migrate_from_old_version.sql` **once** to copy old answers and analyses.
Old accounts keep working.

## 4. Set the password and API key
Get a key at https://console.groq.com/keys. Never write it into a project file.

Windows PowerShell (same window you run the app from):

    $env:DB_PASSWORD="your-mysql-password"
    $env:GROQ_API_KEY="your-groq-key"

macOS / Linux:

    export DB_PASSWORD='your-mysql-password'
    export GROQ_API_KEY='your-groq-key'

In IntelliJ you can instead add both under **Run > Edit Configurations > Environment variables**.

| Optional variable | Default |
|---|---|
| `DB_USERNAME` | `root` |
| `DB_URL` | `jdbc:mysql://localhost:3306/campusmind_db?createDatabaseIfNotExist=true` |
| `AI_MODEL` | `openai/gpt-oss-120b` |
| `AI_BASE_URL` | `https://api.groq.com/openai/v1` |
| `PORT` | `8080` |

## 5. Run
    .\mvnw.cmd spring-boot:run      (Windows)
    ./mvnw spring-boot:run          (macOS / Linux)

Open http://localhost:8080. Stop with Ctrl+C. Run unit tests with `.\mvnw.cmd test`.

## 6. Project structure
    src/main/java/com/campusmind/
      ai/          calls the AI API
      config/      security (login, protected pages, CSRF)
      controller/  web pages and actions
      entity/      database tables
      repository/  Spring Data JPA queries
      service/     registration, research, PDF analysis, Markdown
    src/main/resources/templates/   Thymeleaf pages
    src/main/resources/static/      CSS, JavaScript, logo
    database/                       SQL scripts
    src/test/java/                  unit tests

## 7. Features
Registration and login with BCrypt hashing; session timeout and logout; dashboard;
research assistant with follow-ups, topic summaries and research ideas; PDF analysis
(summary, problem, objectives, methodology, findings, limitations, future work);
academic notes with topics and search; history with reopen and delete; each student
can only access their own records; responsive layout.

## 8. Limitations
- Scanned or image-only PDFs are rejected (no OCR).
- For papers over about 14,000 characters, only the beginning and end are analysed.
- Groq's free tier has per-minute and daily limits; wait and retry if you hit them.
- AI answers can contain mistakes and are not a source of citations.
- Follow-ups remember the last two exchanges of a session.
- No password reset or email verification. Intended to run locally, not as a public site.
