# Recruiter-AdvancedJava

Java Swing + JDBC desktop portal that lets **students** discover sponsored projects and share submissions while **recruiters/providers** publish opportunities and review enrolled teams. All persistence is handled with a MySQL schema accessed through simple JDBC helpers.

## Repository layout

```
Recruiter-AdvancedJava/
├── JDBC project/
│   ├── src/                        # Swing UI + data-access classes
│   ├── bin/                        # Compiled .class files (generated)
│   └── lib/                        # Place mysql-connector-j.jar here
└── README.md                       # You are here
```

Key entry points:

- `Main.java` – boots the Swing shell and exposes student/provider login tabs.
- `DBConnection.java` – centralizes JDBC URL, username, and password.
- `Student*.java` / `Provider*.java` – role-specific flows (sign-up, profile, project listings, submissions, dashboards).

## Features

- Dual login & sign-up flows for students (`StudentLoginPanel`, `StudentNewAccount`) and providers (`ProviderLoginPanel`, `ProviderNewAccount`).
- Provider workflow: capture project brief, tech stack, deadlines, secret passkey, and track enrolled teams (`ProviderSignUpFrame`, `ProviderSeeData`, `ProviderSeeWhoEnrolled`).
- Student workflow: maintain multi-member team info, pick up to three projects, submit solution links, and view/update their profile (`StudentSignUpFrame`, `StudentSeeProjects`, `StudentSubmitProject`, `StudentSubmitProjectLinks`, `StudentViewProfile`).
- Rich Swing UI with tabbed login, table-based project browser, and guarded edit prompts (re-authentication required before editing submissions).
- Direct JDBC persistence with transaction handling and optimistic insert/update logic (update if record exists, insert otherwise).

## Tech stack

- Java 11+ (tested with recent JDKs)
- Swing / AWT UI toolkit
- MySQL 8.x (schema: `jdbc_recruiter_project`)
- JDBC driver: `mysql-connector-j` (drop the JAR into `JDBC project/lib`)
- Build tooling: plain `javac` or VS Code Java extension (no Gradle/Maven)

## Prerequisites

1. Install a JDK (11 or newer) and ensure `java`/`javac` are on your `PATH`.
2. Install MySQL Server ≥ 8.0 and create a database named `jdbc_recruiter_project`.
3. Download `mysql-connector-j-<version>.jar` and place it inside `JDBC project/lib/`.
4. (Optional) VS Code with the Java Extension Pack for GUI editing/debugging.

## Database setup

Create the schema and tables used throughout the app. Column names map 1:1 to the JDBC code, so changing them requires code updates.

```sql
CREATE DATABASE IF NOT EXISTS jdbc_recruiter_project;
USE jdbc_recruiter_project;

CREATE TABLE student_user_login (
  s_username      VARCHAR(100) PRIMARY KEY,
  s_password      VARCHAR(100) NOT NULL,
  user_passkey    VARCHAR(32)  NOT NULL
);

CREATE TABLE provider_user_login (
  provider_username VARCHAR(100) PRIMARY KEY,
  provider_password VARCHAR(100) NOT NULL,
  p_passkey         VARCHAR(64)  NOT NULL
);

CREATE TABLE student_information (
  s_username        VARCHAR(100) PRIMARY KEY,
  student_name      VARCHAR(150),
  member_2          VARCHAR(150),
  member_3          VARCHAR(150),
  member_4          VARCHAR(150),
  leader_mail       VARCHAR(150),
  alternate_mail    VARCHAR(150),
  contac_no         VARCHAR(30),
  alternate_contact VARCHAR(30),
  project_idea_1    VARCHAR(200),
  project_idea_2    VARCHAR(200),
  project_idea_3    VARCHAR(200),
  submission_1      VARCHAR(500),
  submission_2      VARCHAR(500),
  submission_3      VARCHAR(500)
);

CREATE TABLE provider_information (
  pid                    INT PRIMARY KEY,
  provider_username      VARCHAR(100) UNIQUE,
  head                   VARCHAR(150),
  organization           VARCHAR(150),
  sponsoredBy            VARCHAR(150),
  co_organizer           VARCHAR(150),
  co_sponsored           VARCHAR(150),
  last_date_of_submission VARCHAR(50),
  ExpectedTechnology1    VARCHAR(100),
  ExpectedTechnology2    VARCHAR(100),
  ExpectedTechnology3    VARCHAR(100),
  ExpectedTechnology4    VARCHAR(100),
  ExpectedTechnology5    VARCHAR(100),
  project_name           VARCHAR(200),
  project_description    TEXT,
  others                 TEXT,
  passkey                VARCHAR(64)
);
```

Feel free to extend the schema (foreign keys, timestamps, etc.)—just mirror the changes in the DAO logic.

## Configuration

Edit `JDBC project/src/DBConnection.java` to match your local database URL, username, and password. For example:

```java
private static final String URL = "jdbc:mysql://localhost:3306/jdbc_recruiter_project?useSSL=false&serverTimezone=UTC";
private static final String USER = "root";
private static final String PASSWORD = "<your-password>";
```

If you prefer environment variables, load them before invoking `DriverManager.getConnection`.

## Build & run

From the repository root:

```bash
cd "/Users/<you>/Varad_Project_2024/Recruiter-AdvancedJava/JDBC project"

# Compile every source file into bin/ while adding the MySQL driver to the classpath
javac -cp "lib/mysql-connector-j-8.4.0.jar:src" -d bin src/*.java

# Launch the Swing app (Main shows Student & Provider tabs)
java -cp "bin:lib/mysql-connector-j-8.4.0.jar" Main
```

On Windows, replace `:` with `;` in the classpath. You can also open the folder in VS Code and leverage the built-in Java project launcher.

## Core workflows

- **Student journey**
  1. Register via `StudentNewAccount` (enforces unique username + matching passwords, generates a numeric passkey).
  2. Log in through `StudentLoginPanel`, then land on `StudentHomepage`.
  3. Fill full team profile (`StudentSignUpFrame`) or review it (`StudentViewProfile`).
  4. Browse provider projects (`StudentSeeProjects`) and claim up to three slots (stored as `project_idea_1..3`).
  5. Submit GitHub/demo links per project (`StudentSubmitProjectLinks`) with optional re-auth before editing.

- **Provider journey**
  1. Register via `ProviderNewAccount` (generates UUID-style passkey).
  2. Log in using `ProviderLoginPanel`.
  3. Add or update project briefs in `ProviderSignUpFrame` (auto insert vs. update logic).
  4. Review saved data (`ProviderSeeData`) or see all enrolled teams plus submission links (`ProviderSeeWhoEnrolled`).

Both flows share the same DB connection helper, so connection pooling or ORM layers can be added later if needed.

## Troubleshooting

- **JDBC driver errors** – ensure the correct Connector/J JAR is on the runtime classpath and matches your MySQL server version.
- **`Communications link failure`** – verify MySQL is running and `DBConnection.URL` points to the right host/port/schema.
- **GUI not opening** – Swing requires a desktop environment; run locally (not on a headless server) or use `xvfb`.
- **Schema mismatch** – if you rename columns or tables, search the `/src` folder for the old identifiers and update SQL strings.

## Next steps

- Secure passwords with hashing/salting rather than storing in plain text.
- Replace inline SQL with prepared DAO classes or an ORM.
- Package via Maven/Gradle for easier dependency handling.
- Add automated tests (UI smoke via AssertJ-Swing or integration tests for the DB layer).

Happy hacking!

