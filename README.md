# CHAD
Chess History, Analytics & Development

A Java desktop app for importing and exploring chess games.

## Features
- Import games from a local PGN file or from Lichess by username
- Browse your game library and search by player, event, date or result
- Bookmark games and add notes (saved locally between sessions)
- Review games where you lost the most rating
- Opening and performance statistics, including time control filtering


## Performance Dashboard

Click "Performance" after importing games, then enter the username of the player you want to analyze.

The dashboard provides an overview of the selected player's chess performance:
- Total completed games
- Wins, draws, and losses
- Win rate, calculated as `(wins / total completed games) * 100`
- A visual results breakdown showing the percentage of wins, draws, and losses

### Filters

Use the dropdown menus to analyze specific games:

- **Playing As:** Select `ALL`, `WHITE`, or `BLACK` to view results across both colours or only games played as White or Black.
- **Time Control:** Select `ALL`, `BLITZ`, or `RAPID` to analyze games by time control.
- Both filters can be combined, and the statistics update automatically when a filter changes.

Time controls are classified using the PGN `TimeControl` tag.

The estimated game duration is:

`initial seconds + 40 * increment seconds`

- **Blitz:** At least 180 seconds but less than 480 seconds.
- **Rapid:** At least 480 seconds but less than 1500 seconds.
- Games outside these ranges, or games without a valid time-control tag, are excluded when filtering by Blitz or Rapid.

### Calculation Rules

- Player usernames are matched case-insensitively.
- Only games involving the selected player are counted.
- Unfinished games (result `*`) are excluded.
- Wins and losses are calculated from the selected player's perspective.
- Draws count toward total completed games.
- When no completed games match the filters, the dashboard displays zero statistics.

### Architecture and Testing

The Performance Dashboard follows the project's Clean Architecture structure:

- `PerformanceCalculator` and `TimeControlClassifier` implement the core calculation and filtering logic.
- `PerformanceInteractor` handles the use case.
- `PerformanceController`, `PerformancePresenter`, and `PerformanceViewModel` connect the use case to the UI.
- `PerformanceDashboardPanel` displays the results and filter controls.
- `Main` creates and connects the dependencies.

Unit tests:
- `PerformanceCalculatorTest` verifies statistics, player filtering, colour filtering, time-control filtering, and edge cases.
- `TimeControlClassifierTest` verifies time-control classification, boundaries, increments, and invalid inputs.
- `PerformanceInteractorTest` verifies the use-case interaction.

Run the Performance tests with:

```bash
./gradlew test --tests 'use_case.PerformanceCalculatorTest' --tests 'use_case.TimeControlClassifierTest' --tests 'use_case.PerformanceInteractorTest'
```

## Openings
Click "Openings" and enter a username to see how that player does in each opening.
- Games are grouped by opening name, with games played, W/D/L and win rate
- Openings with fewer than 5 games are labelled "Small sample"
- Games with no opening info show as "Unknown"
- The name comes from the PGN `Opening` tag, or the `ECO` tag if there is no `Opening` tag
- Lichess imports ask for `opening=true` so these tags are included
- Classes: `OpeningsPanel`, `OpeningsController`, `OpeningsInputBoundary`, `OpeningsInteractor`,
  `OpeningsOutputBoundary`, `OpeningsPresenter`, `OpeningsViewModel`

## Review Games
Click "Review Games" and select a player from the imported games to see which games cost them the most rating.
- Games where the selected player lost rating are listed in descending order of Elo lost
- Rating changes come from the PGN `WhiteRatingDiff` and `BlackRatingDiff` tags
- Mark games as reviewed using the "Reviewed" checkbox and type takeaways in the "Review" column
- Reviewed status and review notes are saved locally between sessions via `LibraryStore`
- Click "Unreviewed only" to hide games that have already been reviewed
- Classes: `ReviewGamesButton`, `ReviewGamesController`, `ReviewGamesInputBoundary`, `ReviewGamesInteractor`,
  `ReviewGamesOutputBoundary`, `ReviewGamesPresenter`, `ReviewGamesViewModel`, `ReviewFilter`

## Getting Started
Requires Java 17 or newer.

```
./gradlew run
```

Run the tests with `./gradlew test`.

## Project Structure
The code follows a clean architecture layout under `src/main/java`:
- `entity` – core data classes (games, statistics, filters)
- `use_case` – application logic (search, review, openings, performance)
- `data_access` – PGN parsing, Lichess import and local storage
- `view` – Swing user interface
- `app` – entry point (`Main`)
