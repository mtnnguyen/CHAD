package use_case;

import entity.GameSummary;
import entity.PerformanceFilter;
import entity.PerformanceStats;
import entity.TimeControlFilter;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PerformanceCalculatorTest {

    private final PerformanceCalculator calculator =
            new PerformanceCalculator();

    private GameSummary game(
            String white,
            String black,
            String result,
            String timeControl
    ) {
        return new GameSummary(
                white,
                black,
                "Rated game",
                "2026.12.04",
                result,
                "[TimeControl \"" + timeControl + "\"]"
        );
    }

    @Test
    void calculatesWinsDrawsAndLosses() {
        List<GameSummary> games = List.of(
                game("Adam", "Bob", "1-0", "180+2"),
                game("Charlie", "Adam", "1-0", "180+2"),
                game("Adam", "David", "1/2-1/2", "600+0"),
                game("Eve", "Adam", "0-1", "600+0")
        );

        PerformanceStats stats =
                calculator.calculate(games, "Adam");

        assertEquals(4, stats.totalGames());
        assertEquals(2, stats.wins());
        assertEquals(1, stats.draws());
        assertEquals(1, stats.losses());
        assertEquals(50.0, stats.winRate(), 0.0001);
    }

    @Test
    void filtersWhiteGames() {
        List<GameSummary> games = List.of(
                game("Adam", "Bob", "1-0", "180+2"),
                game("Charlie", "Adam", "1-0", "180+2"),
                game("Adam", "David", "1/2-1/2", "600+0")
        );

        PerformanceStats stats = calculator.calculate(
                games,
                "Adam",
                PerformanceFilter.WHITE
        );

        assertEquals(
                new PerformanceStats(2, 1, 1, 0),
                stats
        );
    }

    @Test
    void filtersBlackGames() {
        List<GameSummary> games = List.of(
                game("Adam", "Bob", "1-0", "180+2"),
                game("Charlie", "Adam", "1-0", "180+2"),
                game("Eve", "Adam", "0-1", "600+0")
        );

        PerformanceStats stats = calculator.calculate(
                games,
                "Adam",
                PerformanceFilter.BLACK
        );

        assertEquals(
                new PerformanceStats(2, 1, 0, 1),
                stats
        );
    }

    @Test
    void filtersBlitzGames() {
        List<GameSummary> games = List.of(
                game("Adam", "Bob", "1-0", "180+2"),
                game("Charlie", "Adam", "1-0", "180+2"),
                game("Adam", "David", "1/2-1/2", "600+0")
        );

        PerformanceStats stats = calculator.calculate(
                games,
                "Adam",
                PerformanceFilter.ALL,
                TimeControlFilter.BLITZ
        );

        assertEquals(
                new PerformanceStats(2, 1, 0, 1),
                stats
        );
    }

    @Test
    void filtersRapidGames() {
        List<GameSummary> games = List.of(
                game("Adam", "Bob", "1-0", "180+2"),
                game("Adam", "David", "1/2-1/2", "600+0"),
                game("Eve", "Adam", "0-1", "600+0")
        );

        PerformanceStats stats = calculator.calculate(
                games,
                "Adam",
                PerformanceFilter.ALL,
                TimeControlFilter.RAPID
        );

        assertEquals(
                new PerformanceStats(2, 1, 1, 0),
                stats
        );
    }

    @Test
    void combinesColourAndTimeControlFilters() {
        List<GameSummary> games = List.of(
                game("Adam", "Bob", "1-0", "180+2"),
                game("Charlie", "Adam", "0-1", "180+2"),
                game("Adam", "David", "1-0", "600+0"),
                game("Eve", "Adam", "1-0", "600+0")
        );

        PerformanceStats stats = calculator.calculate(
                games,
                "Adam",
                PerformanceFilter.WHITE,
                TimeControlFilter.BLITZ
        );

        assertEquals(
                new PerformanceStats(1, 1, 0, 0),
                stats
        );
    }

    @Test
    void ignoresGamesWithoutTheRequestedPlayer() {
        List<GameSummary> games = List.of(
                game("Adam", "Bob", "1-0", "180+2"),
                game("Charlie", "David", "0-1", "600+0")
        );

        PerformanceStats stats =
                calculator.calculate(games, "Adam");

        assertEquals(
                new PerformanceStats(1, 1, 0, 0),
                stats
        );
    }

    @Test
    void matchesUsernameCaseInsensitively() {
        List<GameSummary> games = List.of(
                game("ADAM", "Bob", "1-0", "180+2"),
                game("Charlie", "adam", "0-1", "600+0")
        );

        PerformanceStats stats =
                calculator.calculate(games, "Adam");

        assertEquals(
                new PerformanceStats(2, 2, 0, 0),
                stats
        );
    }

    @Test
    void ignoresUnfinishedGames() {
        List<GameSummary> games = List.of(
                game("Adam", "Bob", "*", "180+2"),
                game("Adam", "Charlie", "1-0", "180+2")
        );

        PerformanceStats stats =
                calculator.calculate(games, "Adam");

        assertEquals(
                new PerformanceStats(1, 1, 0, 0),
                stats
        );
    }

    @Test
    void handlesEmptyGameList() {
        PerformanceStats stats =
                calculator.calculate(List.of(), "Adam");

        assertEquals(
                new PerformanceStats(0, 0, 0, 0),
                stats
        );

        assertEquals(0.0, stats.winRate(), 0.0001);
    }

    @Test
    void handlesPlayerWithNoGames() {
        List<GameSummary> games = List.of(
                game("Bob", "Charlie", "1-0", "180+2")
        );

        PerformanceStats stats =
                calculator.calculate(games, "Adam");

        assertEquals(
                new PerformanceStats(0, 0, 0, 0),
                stats
        );
    }

    @Test
    void rejectsInvalidGameResult() {
        List<GameSummary> games = List.of(
                game("Adam", "Bob", "invalid", "180+2")
        );

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculate(games, "Adam")
        );

        assertEquals(
                "Invalid game result: invalid",
                exception.getMessage()
        );
    }
}
