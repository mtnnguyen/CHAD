# CHAD
Chess History, Analytics & Development

A Java desktop app for importing and exploring chess games.

## Features
- Import games from a local PGN file or from Lichess by username
- Browse your game library and search by player, event, date or result
- Bookmark games and add notes (saved locally between sessions)
- Review games where you lost the most rating
- Opening and performance statistics, including time control filtering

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
