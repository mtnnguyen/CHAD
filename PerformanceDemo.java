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

    }
}