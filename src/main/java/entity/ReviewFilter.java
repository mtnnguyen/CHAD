package entity;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/**
 * Filters and inspects games for review using rating diff data.
 */
public final class ReviewFilter {

    private ReviewFilter() {
    }

    /** Returns the WhiteRatingDiff for the game. */
    public static Integer whiteRatingDiff(GameSummary game) {
        return game.whiteRatingDiff();
    }

    /** Returns the BlackRatingDiff for the game. */
    public static Integer blackRatingDiff(GameSummary game) {
        return game.blackRatingDiff();
    }

    /**
     * Returns the rating diff for the given player in this game,
     * or null if the player did not play or the tag is missing.
     */
    public static Integer ratingDiffFor(GameSummary game, String username) {
        if (username == null || username.isBlank()) {
            return null;
        }
        if (username.equalsIgnoreCase(game.white())) {
            return game.whiteRatingDiff();
        }
        if (username.equalsIgnoreCase(game.black())) {
            return game.blackRatingDiff();
        }
        return null;
    }

    /**
     * Returns games where the given player lost rating (negative rating diff),
     * sorted in descending order of Elo lost (largest loss first).
     */
    public static List<GameSummary> gamesToReview(List<GameSummary> games, String username) {
        if (username == null || username.isBlank()) {
            return List.of();
        }

        String trimmed = username.strip();
        List<GameSummary> losses = new ArrayList<>();
        for (GameSummary game : games) {
            Integer diff = ratingDiffFor(game, trimmed);
            if (diff != null && diff < 0) {
                losses.add(game);
            }
        }

        losses.sort(Comparator.comparingInt(game -> ratingDiffFor(game, trimmed)));
        return losses;
    }

    /**
     * Returns all distinct player names found in the given games (ignoring blank or "?" placeholders),
     * deduplicated case-insensitively and sorted alphabetically.
     */
    public static List<String> availablePlayers(List<GameSummary> games) {
        Map<String, String> players = new TreeMap<>();
        for (GameSummary game : games) {
            addPlayer(players, game.white());
            addPlayer(players, game.black());
        }
        return List.copyOf(players.values());
    }

    private static void addPlayer(Map<String, String> players, String name) {
        if (name == null) {
            return;
        }
        String trimmed = name.strip();
        if (trimmed.isEmpty() || "?".equals(trimmed)) {
            return;
        }
        players.putIfAbsent(trimmed.toLowerCase(Locale.ROOT), trimmed);
    }
}
