# Sports Event Management System

A desktop application for managing college sports event registrations, teams, and results — built with **JavaFX** for the UI and **Oracle PL/SQL** for all core business logic. Individual and team registrations, result entry, and validation are handled entirely by stored procedures and triggers in the database, with the Java layer acting as a thin, reactive client.

## Overview

This system lets an admin:
- Register students for individual sporting events
- Register teams (with members) for team events
- Record results for individual and team events
- Run predefined analytical queries (e.g. event participation counts, team sizes) via a "Query Lab"

All of the validation and write logic — duplicate-registration checks, team-size rules, result recording — lives in the database as PL/SQL procedures, functions, and triggers, not in the Java code. The JavaFX app calls these through `CallableStatement`, so the UI stays a presentation layer while Oracle enforces data integrity.

## Tech Stack

| Layer | Technology |
|---|---|
| UI | JavaFX (custom dark-themed dashboard, no FXML — built programmatically) |
| Database | Oracle Database (XE), accessed via Oracle JDBC (`ojdbc8`/`ojdbc11`) |
| Business logic | PL/SQL stored procedures, functions, and triggers |
| Build/Run | Java (VS Code Java project layout: `src`, `lib`, `bin`) |

## Database Design

**10 normalized tables**, including:
- `STUDENT`, `COACH`, `EVENT`, `TEAM`, `TEAM_MEMBER`
- `REGISTRATION`, `TEAM_REGISTRATION`
- `PERFORMANCE`, `TEAM_PERFORMANCE`
- `INDIVIDUAL_RESULT`, `TEAM_RESULT`

**PL/SQL objects:**
- **Functions:** `get_student_event_count`, `get_team_size`
- **Procedures:** `register_student_event`, `register_team_event`, `add_student_result`, `add_team_result`
- **Triggers:** `trg_validate_indiv_reg` and `trg_validate_team_reg` — both `BEFORE INSERT` triggers that enforce event-type integrity and prevent invalid or duplicate registrations before a row is ever written

SQL setup is split into two scripts:
- `sql_script/project_setup.sql` — sequences, tables, constraints (drops and recreates cleanly on rerun)
- `sql_script/plsql_setup.sql` — functions, procedures, and triggers

## Project Structure

```
SportsEventManagementSystem/
├── src/
│   ├── app/
│   │   └── MainApp.java          # JavaFX entry point
│   ├── db/
│   │   └── DBConnection.java     # Singleton Oracle JDBC connection manager
│   └── ui/
│       └── MainDashboard.java    # Full UI: sidebar nav, registration/results/query-lab pages
├── sql_script/
│   ├── project_setup.sql         # Schema: sequences + tables
│   └── plsql_setup.sql           # Functions, procedures, triggers
├── lib/                          # JavaFX + Oracle JDBC dependency jars
├── bin/                          # Compiled .class output
└── Sports_Event_Management_Report.docx
```

## Prerequisites

- JDK 17+ (JavaFX-compatible)
- Oracle Database (XE or equivalent) running locally, with a pluggable database `XEPDB1`
- Visual Studio Code with the Java Extension Pack (project is preconfigured for VS Code)

## Setup & Running

1. **Set up the database.** Connect to your Oracle instance as the target schema user and run, in order:
   ```sql
   @sql_script/project_setup.sql
   @sql_script/plsql_setup.sql
   ```

2. **Configure the connection.** Update the credentials in `src/db/DBConnection.java` to match your Oracle setup:
   ```java
   private static final String URL      = "jdbc:oracle:thin:@localhost:1521/XEPDB1";
   private static final String USERNAME = "your_username";
   private static final String PASSWORD = "your_password";
   ```

3. **Run the app.** Open the project in VS Code (Java Extension Pack will pick up `src`/`lib`/`bin` automatically) and run `MainApp.java`, or from the command line:
   ```bash
   javac -cp "lib/*" -d bin src/app/*.java src/db/*.java src/ui/*.java
   java --module-path lib --add-modules javafx.controls,javafx.fxml -cp "bin;lib/*" app.MainApp
   ```

## Features

- **Individual event registration** — validated and inserted via `register_student_event`
- **Team registration** — team creation, member assignment, and event registration via `register_team_event`
- **Result entry** — individual and team results recorded via `add_student_result` / `add_team_result`
- **Query Lab** — a set of predefined analytical queries built on the helper functions
- **Duplicate/integrity protection** — enforced at the database level via `BEFORE INSERT` triggers, so invalid data can't be written even if the UI is bypassed

## Notes

This was originally built as an academic database systems project, with an emphasis on doing validation and business logic in PL/SQL rather than in application code — a deliberate design choice to demonstrate stored procedures, functions, and trigger-based integrity enforcement in Oracle.
