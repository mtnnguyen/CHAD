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
    }
}