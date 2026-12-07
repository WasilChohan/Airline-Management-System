# Airline Management System

A JavaFX desktop application for managing flights and bookings with a MySQL backend. It demonstrates object-oriented models, JDBC persistence, Java collections, and separate admin and customer workflows.

## Features

- Admin: add flights, update prices, view available flights, and cancel flights.
- Customer: sign up, log in, search available routes, book seats, and view a booking using its PNR and surname.
- Web check-in: mark a booking checked in using its PNR and surname. Check-in is permitted only while the flight is available; this demo does not assign seats or validate departure times.
- Flight status: look up the stored status and remaining seats by flight number. This is database-backed, not a live airline feed.
- Schedules: view available flights and their configured weekly or monthly recurrence.
- MySQL persistence through JDBC and JavaFX FXML screens.

## Technologies and layout

- Java 17, JavaFX 17, MySQL 8+, and MySQL Connector/J.
- `src/controllers/` contains JavaFX event handlers.
- `src/database/` contains JDBC managers and database connection code.
- `src/models/` contains `User`, `Passenger`, and `Flight`.
- `src/views/` contains FXML layouts and CSS.
- `sql/` contains the fresh-install schema and an existing-database migration.
- `lib/` contains the JavaFX and MySQL Connector/J libraries.

## Database setup

1. Install Java 17, MySQL 8+, and Visual Studio Code with the Java extensions.
2. Start the MySQL service.
3. For a fresh database, run `sql/schema.sql` in MySQL Workbench or a MySQL client. It creates `airline_db` and the `customers`, `flights`, and `bookings` tables.
4. If you already have this project's tables, run `sql/migrate_checkin.sql` once to add the `bookings.checked_in` column required by web check-in. Back up existing data before schema changes.
5. Update the local URL, username, and password in `src/database/DatabaseConnection.java` to match your MySQL installation. Do not commit personal database credentials.
6. Open the project folder in VS Code and run the `Run MainApp` launch configuration. The project already references the libraries in `lib/`.

The schema enforces unique customer emails, flight numbers, and PNRs; positive flight prices; nonnegative seat counts; valid flight statuses and schedule types; and a booking-to-flight foreign key. Application validation also requires a positive initial seat count and different origin/destination locations.

## Data structures and complexity

- `FlightManager` stores rows read from MySQL in a `List<Flight>` backed by an `ArrayList`. Appending each row is amortized O(1); storing `n` flights takes O(n) space.
- `CustomerController` filters the loaded flights by origin and destination with one pass. For `n` available flights, this takes O(n) time and O(k) additional space for `k` matches.
- The controller uses two `HashSet<String>` collections to remove duplicate origin and destination choices. Set insertion is O(1) on average, so collecting unique locations from `n` flights is O(n) average time and O(u) space for `u` unique locations.
- JavaFX `ObservableList` collections provide the data displayed by the UI lists and tables; building them from `n` values takes O(n) time and space.
- Database query costs depend on the database engine and indexes. The schema indexes unique flight numbers, emails, and PNRs. The in-memory route filter is linear in the number of available flights loaded.

## Application workflow

```mermaid
flowchart TD
    A[Start application] --> B[Login screen]
    B -->|Admin login| C[Admin flight management]
    C --> D[Add, update, cancel, or list flights]
    D --> DB[(MySQL database)]
    B -->|Customer login or signup| E[Customer portal]
    E --> F[Search route]
    F --> G[Book selected flight]
    G --> H[Decrease available seats and save PNR in one transaction]
    H --> DB
    E --> I[Find booking or check in with PNR and surname]
    I --> DB
    E --> J[Check stored flight status or view schedules]
    J --> DB
```

## Manual verification checklist

Run these checks against a development database, not data you need to preserve:

1. Sign up with a new email, then log in; try a duplicate email and incorrect password.
2. As admin, add a flight with valid values. Confirm zero/negative price, zero/negative seats, identical endpoints, and nonnumeric values are rejected.
3. Search using the flight's origin and destination and confirm it appears; search a different route and confirm it does not.
4. Book a flight with one remaining seat. Confirm a PNR is returned, the seat count decreases, and a second booking is rejected.
5. Find the booking with the correct PNR and surname; check in once, repeat check-in, and try an incorrect surname.
6. Look up a flight by number and view its schedule. Cancel a flight as admin and confirm it no longer appears as available.
7. Stop MySQL in a controlled development environment and verify the UI reports database errors instead of treating them as invalid credentials or an empty result.

Record the actual outcomes and capture screenshots of the login, admin flight table, customer search results, successful booking, check-in result, status, and schedules for the report. Do not describe a checklist case as passed until you have run it.

## Report preparation

Use the supplied course template and rubric. The project evidence above can support the problem model, data-structure rationale, operations, flowchart, complexity analysis, implementation, and test-results sections. Include your own 100–150 word abstract, references, conclusion, and captioned screenshots; write and format the submitted report in your own words and preserve the template's formatting.

Before submission, fill in the student and course details, add genuine application screenshots, and record only test results you have actually verified. Review and write the report in your own words, as required by the course template.

Public repository: <https://github.com/WasilChohan/Airline-Management-System>

## Limitations

This educational demo stores recurring schedule text, not dated departures, and its status is the value saved in the local database rather than a live airline status. Check-in only records a boolean flag; it does not issue boarding passes or assign seats. Customer passwords are currently stored by the existing application logic without hashing, so this project should not be used with real credentials.
