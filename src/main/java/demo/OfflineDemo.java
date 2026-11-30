package demo;

import data_access.PgnParser;
import entity.GameSummary;
import entity.PerformanceStats;
import use_case.PerformanceCalculator;
import use_case.ReviewFilter;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

/** Shared offline fixture for the desktop app and console walkthrough. */
public final class OfflineDemo {
    private OfflineDemo() {
    }

    public static List<GameSummary> loadGames() throws IOException {
        try (InputStream input = OfflineDemo.class.getResourceAsStream("/demo/games.pgn")) {
            if (input == null) {
                throw new IOException("Bundled demo games are missing.");
            }
            return PgnParser.parse(new String(input.readAllBytes(), StandardCharsets.UTF_8));
        }
    }

    public static void main(String[] args) throws IOException {
        List<GameSummary> games = loadGames();
        PerformanceStats stats = new PerformanceCalculator().calculate(games, "Adam");
        System.out.println("CHAD offline demo - fictional sample games for Adam");
        System.out.println("Loaded games: " + games.size());
        System.out.printf(Locale.ROOT, "Completed: %d | Wins: %d | Draws: %d | Losses: %d | Win rate: %.1f%%%n",
                stats.totalGames(), stats.wins(), stats.draws(), stats.losses(), stats.winRate());
        System.out.println("Review queue (largest rating loss first):");
        for (GameSummary game : ReviewFilter.gamesToReview(games, "Adam")) {
            System.out.println(game.white() + " vs " + game.black() + " | " + game.date()
                    + " | Rating change: " + ReviewFilter.ratingDiffFor(game, "Adam"));
        }
    }
}
