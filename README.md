# CHAD — Chess History, Analytics & Development

CHAD is a Java Swing desktop application for importing, organizing, reviewing, and analyzing chess games. It helps players understand their performance, identify games worth reviewing, and track their progress.

PRESENTATION LINK: https://canva.link/3vizsdznx7qjulv

Built for **CSC207 — Software Design** at the University of Toronto.

## Features

CHAD provides five main features:

| Feature | Description |
|---|---|
| Game Import | Import games from Lichess or local PGN files, avoiding duplicates. |
| Game Library | Search games by player, event, date, or result. Add bookmarks and personal notes. |
| Review Games | Identify games with rating losses, record takeaways, and track review progress. |
| Performance Dashboard | View win/loss statistics with piece-colour and time-control filters. |
| Opening Analysis | Compare openings by games played, results, and win rate. |

## Getting Started

### Requirements

- Java 17 or newer
- Git (to clone the repository)
- Internet connection for Lichess imports

### Installation

Clone the repository:

```bash
git clone https://github.com/mtnnguyen/CHAD.git
cd CHAD
```

Run the application:

```bash
./gradlew run
```

Run all tests:

```bash
./gradlew clean test
```

On Windows, use `gradlew.bat` instead of `./gradlew`.

## Using CHAD

### 1. Import Games

Import chess games using either a local `.pgn` file or a Lichess username.

The Lichess integration requests up to 100 recent games through:

```http
GET https://lichess.org/api/games/user/{username}?max=100&opening=true
```

The API returns PGN records containing game information such as players, results, and opening metadata. CHAD parses the records and avoids duplicate imports.

Local PGN import is also available without an internet connection.

### 2. Game Library

Browse and search imported games by player, event, date, or result.

Users can bookmark games, add personal notes, and return to them later. Bookmarks and notes are saved locally.

### 3. Review Games

Select a player to view games where they lost rating, ordered by Elo lost.

- Rating changes are read from PGN metadata.
- Mark games as reviewed.
- Record review notes and takeaways.
- Use the "Unreviewed only" filter to track remaining games.

This feature requires rating-change information in the imported PGN.

### 4. Performance Dashboard

Select a player to view:

- Total completed games
- Wins, draws, and losses
- Win rate and visual results breakdown
- Performance as White, Black, or both
- Performance across Blitz, Rapid, or all time controls

Filters can be combined, and statistics update automatically.

Win rate is calculated as:

`Win Rate = (Wins / Completed Games) × 100`

Unfinished games are excluded. Time-control filtering uses the PGN `TimeControl` tag and an estimated duration of `initial seconds + 40 × increment seconds`.

- **Blitz:** 180 to less than 480 seconds
- **Rapid:** 480 to less than 1500 seconds

Games without valid time-control metadata are excluded from Blitz/Rapid-specific results.

### 5. Opening Analysis

Select a player to compare their performance across chess openings.

CHAD displays each opening's total games, wins, draws, losses, and win rate. Openings are sorted by frequency.

- Uses PGN `Opening` tags, falling back to `ECO` when necessary.
- Missing opening information is grouped as "Unknown".
- Openings with fewer than five completed games are marked "Small sample".
- Unfinished games are excluded.

## Data Persistence

CHAD stores data locally so information remains available between sessions.

| File | Stored information |
|---|---|
| `~/.chad/games.pgn` | Imported chess games |
| `~/.chad/library.properties` | Bookmarks, notes, review status, and review comments |

The application reloads saved data when restarted. Game records and user annotations are stored separately.

File writes use temporary files and atomic replacement to reduce the risk of damaging previously saved data.

## Architecture and Design

CHAD follows **Clean Architecture**, separating business logic from the user interface and data storage.

The main packages under `src/main/java` are:

| Package | Responsibility |
|---|---|
| `entity` | Chess data, statistics, and filters |
| `use_case` | Business logic and use-case boundaries |
| `interface_adapter` | Controllers, presenters, and ViewModels |
| `data_access` | PGN parsing, Lichess API, and file persistence |
| `view` | Java Swing user interface |
| `app` | Application entry point and dependency wiring |

### SOLID Principles

**Single Responsibility Principle (SRP):** Business calculations and UI rendering are separated. For example, `PerformanceCalculator` calculates statistics while `PerformanceDashboardPanel` displays them.

**Dependency Inversion Principle (DIP):** Components depend on interfaces rather than concrete implementations. For example, `PerformanceController` depends on `PerformanceInputBoundary`, which is implemented by `PerformanceInteractor`.

### Design Pattern and Extensibility

CHAD implements the **Observer pattern** using Java's `PropertyChangeSupport`.

For example, `PerformanceViewModel` publishes statistics changes, and `PerformanceDashboardPanel` listens for updates.

This also provides an extension point: additional visualizations could subscribe to the same ViewModel without modifying the existing statistical calculations.

## Testing and Code Quality

The project uses **JUnit 5** for automated testing and **Checkstyle** for code-style checks.

Tests cover core calculations, filters, use-case interactions, presenters, and persistence behavior.

Useful commands:

```bash
# Run all tests
./gradlew clean test

# Run Checkstyle
./gradlew checkstyleMain checkstyleTest

# Run the offline sample demo
./gradlew offlineDemo
```

Checkstyle currently reports violations without failing the build (`ignoreFailures = true`). A successful build should therefore not be treated as proof that all style checks passed.

## Team

CSC207 — Group 01

| Member | Main responsibility |
|---|---|
| Sam | Game Import |
| Kai | Game Library |
| Ruzhen | Review Games |
| Adam | Performance Dashboard |
| Martin | Opening Analysis |

## Technologies

- Java 17
- Java Swing
- Gradle
- JUnit 5
- Checkstyle
- Lichess API
- PGN file format

## Project Repository

https://github.com/mtnnguyen/CHAD
