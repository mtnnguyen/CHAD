# CHAD
Chess History, Analytics &amp; Development

## Offline import demo

Run `./gradlew run` (`.\gradlew.bat run` on Windows). Choose **Import Games → Sample Games**
to load three games without contacting Lichess. Import the sample again and check that
the status reports zero new games and three duplicates skipped. To exercise the local
file picker, choose **Local PGN File** and select `src/main/resources/sample-games.pgn`.

Imported games are held for the current session. Notes and bookmarks are saved and
reattach when you import the same PGN again.

Run the automated tests with `./gradlew test` (`.\gradlew.bat test` on Windows).
