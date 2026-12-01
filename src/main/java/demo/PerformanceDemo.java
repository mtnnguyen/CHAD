package demo;

import entity.GameSummary;
import entity.PerformanceFilter;
import entity.PerformanceStats;
import entity.TimeControlFilter;
import use_case.PerformanceCalculator;
import use_case.TimeControlClassifier;
import data_access.PgnParser;

import java.util.List;

public class PerformanceDemo {

    public static void main(String[] args) {

        List<GameSummary> games = List.of(
                new GameSummary("Adam", "Bob", "Rapid",
                        "2026.11.01", "1-0", ""),

                new GameSummary("Alice", "Adam", "Blitz",
                        "2026.11.02", "1-0", ""),

                new GameSummary("Adam", "Charlie", "Rapid",
                        "2026.11.03", "1/2-1/2", "")
        );

        PerformanceCalculator calculator =
                new PerformanceCalculator();

        PerformanceStats stats =
                calculator.calculate(games, "Adam");

        System.out.println("Total games: " + stats.totalGames());
        System.out.println("Wins: " + stats.wins());
        System.out.println("Draws: " + stats.draws());
        System.out.println("Losses: " + stats.losses());
        System.out.println("Win rate: " + stats.winRate() + "%");

        // TEST 2: Empty dataset
        PerformanceStats emptyStats =
                calculator.calculate(List.of(), "Adam");

        System.out.println("Empty dataset: "
                + emptyStats.totalGames()
                + " games, "
                + emptyStats.winRate()
                + "% win rate");

        // TEST 3: Unfinished game
        List<GameSummary> unfinishedGames = List.of(
                new GameSummary(
                        "Adam", "Bob", "Casual",
                        "2026.11.16", "*", ""
                )
        );

        PerformanceStats unfinishedStats =
                calculator.calculate(unfinishedGames, "Adam");

        System.out.println("Unfinished games counted: "
                + unfinishedStats.totalGames());

        // TEST 4: Colour filters
        System.out.println("\n--- Colour Filter Tests ---");

        List<GameSummary> filterGames = List.of(
                new GameSummary("Adam", "Bob", "Blitz",
                        "2026.11.26", "1-0", ""),
                new GameSummary("Charlie", "Adam", "Blitz",
                        "2026.11.26", "0-1", ""),
                new GameSummary("Adam", "David", "Rapid",
                        "2026.11.26", "1/2-1/2", ""),
                new GameSummary("Eve", "Adam", "Rapid",
                        "2026.11.26", "1-0", "")
        );

        PerformanceStats allStats =
                calculator.calculate(filterGames, "Adam",
                        PerformanceFilter.ALL);

        PerformanceStats whiteStats =
                calculator.calculate(filterGames, "Adam",
                        PerformanceFilter.WHITE);

        PerformanceStats blackStats =
                calculator.calculate(filterGames, "Adam",
                        PerformanceFilter.BLACK);

        System.out.println("ALL: " + allStats);
        System.out.println("WHITE: " + whiteStats);
        System.out.println("BLACK: " + blackStats);

        // TEST 5: No games matching the selected colour
        List<GameSummary> onlyWhiteGames = List.of(
                new GameSummary("Adam", "Bob", "Rapid",
                        "2026.11.26", "1-0", "")
        );

        PerformanceStats noBlackGames =
                calculator.calculate(onlyWhiteGames, "Adam",
                        PerformanceFilter.BLACK);

        System.out.println("No Black games: " + noBlackGames);

        // TEST 6: Case-insensitive username
        PerformanceStats lowercaseStats =
                calculator.calculate(filterGames, "adam",
                        PerformanceFilter.WHITE);

        System.out.println("Lowercase username: " + lowercaseStats);

        // Automatically verify colour filter results
        checkStats(allStats, 4, 2, 1, 1);
        checkStats(whiteStats, 2, 1, 1, 0);
        checkStats(blackStats, 2, 1, 0, 1);
        checkStats(noBlackGames, 0, 0, 0, 0);
        checkStats(lowercaseStats, 2, 1, 1, 0);

        System.out.println("All colour filter checks passed!");

        // TEST 7: Time-control and combined filters
        System.out.println("\n--- Time Control Filter Tests ---");

        List<GameSummary> timedGames = List.of(
                new GameSummary("Adam", "Bob", "Rated Blitz",
                        "2026.11.26", "1-0",
                        "[TimeControl \"180+2\"]"),
                new GameSummary("Charlie", "Adam", "Rated Blitz",
                        "2026.11.26", "0-1",
                        "[TimeControl \"180+2\"]"),
                new GameSummary("Adam", "David", "Rated Rapid",
                        "2026.11.26", "1/2-1/2",
                        "[TimeControl \"600+0\"]"),
                new GameSummary("Eve", "Adam", "Rated Rapid",
                        "2026.11.26", "1-0",
                        "[TimeControl \"600+0\"]"),
                new GameSummary("Adam", "Frank", "Unknown",
                        "2026.11.26", "1-0", "")
        );

        PerformanceStats blitzStats =
                calculator.calculate(timedGames, "Adam",
                        PerformanceFilter.ALL, TimeControlFilter.BLITZ);

        PerformanceStats rapidStats =
                calculator.calculate(timedGames, "Adam",
                        PerformanceFilter.ALL, TimeControlFilter.RAPID);

        PerformanceStats whiteRapidStats =
                calculator.calculate(timedGames, "Adam",
                        PerformanceFilter.WHITE, TimeControlFilter.RAPID);

        PerformanceStats blackBlitzStats =
                calculator.calculate(timedGames, "Adam",
                        PerformanceFilter.BLACK, TimeControlFilter.BLITZ);

        PerformanceStats allTimedStats =
                calculator.calculate(timedGames, "Adam",
                        PerformanceFilter.ALL, TimeControlFilter.ALL);

        System.out.println("BLITZ: " + blitzStats);
        System.out.println("RAPID: " + rapidStats);
        System.out.println("WHITE + RAPID: " + whiteRapidStats);
        System.out.println("BLACK + BLITZ: " + blackBlitzStats);
        System.out.println("ALL + ALL: " + allTimedStats);


        // Automatically verify combined filter results
        if (!blitzStats.equals(new PerformanceStats(2, 2, 0, 0))) {
            throw new AssertionError("Blitz statistics are incorrect");
        }

        if (!rapidStats.equals(new PerformanceStats(2, 0, 1, 1))) {
            throw new AssertionError("Rapid statistics are incorrect");
        }

        if (!whiteRapidStats.equals(new PerformanceStats(1, 0, 1, 0))) {
            throw new AssertionError("White + Rapid statistics are incorrect");
        }

        if (!blackBlitzStats.equals(new PerformanceStats(1, 1, 0, 0))) {
            throw new AssertionError("Black + Blitz statistics are incorrect");
        }

        if (!allTimedStats.equals(new PerformanceStats(5, 3, 1, 1))) {
            throw new AssertionError("All-games statistics are incorrect");
        }

        System.out.println("All combined filter checks passed!");

        // TEST 8: Time-control classification boundaries
        TimeControlClassifier classifier = new TimeControlClassifier();

        GameSummary blitzBoundary = new GameSummary(
                "Adam", "Bob", "Test", "2026.11.28", "1-0",
                "[TimeControl \"479+0\"]"
        );

        GameSummary rapidBoundary = new GameSummary(
                "Adam", "Bob", "Test", "2026.11.28", "1-0",
                "[TimeControl \"480+0\"]"
        );

        System.out.println("\n--- Boundary Tests ---");
        System.out.println("479 seconds is Blitz: "
                + classifier.matches(blitzBoundary, TimeControlFilter.BLITZ));
        System.out.println("480 seconds is Rapid: "
                + classifier.matches(rapidBoundary, TimeControlFilter.RAPID));

        // TEST 9: Missing and invalid time controls
        GameSummary missingTime = new GameSummary(
                "Adam", "Bob", "Test", "2026.11.28", "1-0", ""
        );

        GameSummary invalidTime = new GameSummary(
                "Adam", "Bob", "Test", "2026.11.28", "1-0",
                "[TimeControl \"invalid\"]"
        );

        System.out.println("\n--- Invalid Time Control Tests ---");
        System.out.println("Missing header excluded from Blitz: "
                + !classifier.matches(missingTime, TimeControlFilter.BLITZ));
        System.out.println("Invalid header excluded from Rapid: "
                + !classifier.matches(invalidTime, TimeControlFilter.RAPID));


        // Automatically verify boundary and invalid-header cases
        if (!classifier.matches(blitzBoundary, TimeControlFilter.BLITZ)) {
            throw new AssertionError("479 seconds should be Blitz");
        }

        if (!classifier.matches(rapidBoundary, TimeControlFilter.RAPID)) {
            throw new AssertionError("480 seconds should be Rapid");
        }

        if (classifier.matches(missingTime, TimeControlFilter.BLITZ)) {
            throw new AssertionError("Missing time control matched Blitz");
        }

        if (classifier.matches(invalidTime, TimeControlFilter.RAPID)) {
            throw new AssertionError("Invalid time control matched Rapid");
        }

        // Verify null PGN values are handled safely
        GameSummary nullPgnGame = new GameSummary(
                "Adam", "Bob", "Test", "2026.11.28", "1-0", null
        );

        if (classifier.matches(nullPgnGame, TimeControlFilter.BLITZ)) {
            throw new AssertionError("Null PGN should not match Blitz");
        }

        if (classifier.matches(nullPgnGame, TimeControlFilter.RAPID)) {
            throw new AssertionError("Null PGN should not match Rapid");
        }

        System.out.println("All classifier checks passed!");

        // TEST 10: Integration with the actual PGN parser
        System.out.println("\n--- PGN Integration Test ---");

        String samplePgn =
                "[Event \"Rated Blitz game\"]\n"
                        + "[White \"Adam\"]\n"
                        + "[Black \"Bob\"]\n"
                        + "[Result \"1-0\"]\n"
                        + "[TimeControl \"180+2\"]\n"
                        + "\n"
                        + "1. e4 e5 1-0\n"
                        + "\n"
                        + "[Event \"Rated Rapid game\"]\n"
                        + "[White \"Charlie\"]\n"
                        + "[Black \"Adam\"]\n"
                        + "[Result \"0-1\"]\n"
                        + "[TimeControl \"600+0\"]\n"
                        + "\n"
                        + "1. d4 d5 0-1\n";

        List<GameSummary> importedGames =
                PgnParser.parse(samplePgn);

        PerformanceStats importedBlitz =
                calculator.calculate(importedGames, "Adam",
                        PerformanceFilter.WHITE, TimeControlFilter.BLITZ);

        PerformanceStats importedRapid =
                calculator.calculate(importedGames, "Adam",
                        PerformanceFilter.BLACK, TimeControlFilter.RAPID);

        if (importedGames.size() != 2) {
            throw new AssertionError("Expected 2 imported games");
        }

        if (!importedBlitz.equals(new PerformanceStats(1, 1, 0, 0))) {
            throw new AssertionError("Imported Blitz statistics are incorrect");
        }

        if (!importedRapid.equals(new PerformanceStats(1, 1, 0, 0))) {
            throw new AssertionError("Imported Rapid statistics are incorrect");
        }

        System.out.println("PGN integration test passed!");

    }

    private static void checkStats(
            PerformanceStats actual,
            int total,
            int wins,
            int draws,
            int losses
    ) {
        PerformanceStats expected =
                new PerformanceStats(total, wins, draws, losses);

        if (!expected.equals(actual)) {
            throw new AssertionError(
                    "Expected " + expected + " but got " + actual
            );
        }
    }
}
