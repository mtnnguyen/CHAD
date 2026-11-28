import java.util.ArrayList;
import java.util.List;

/**
 * Filters and inspects games for review using rating diff data
 */
public final class ReviewFilter {

    private ReviewFilter() {
    }

    /** Returns the WhiteRatingDiff for the game */
    public static Integer whiteRatingDiff(GameSummary game) {
        return game.whiteRatingDiff();
    }

    /** Returns the BlackRatingDiff for the game */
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
     * Returns games that contain WhiteRatingDiff or BlackRatingDiff data.
     */
    public static List<GameSummary> withRatingDiff(List<GameSummary> games) {
        List<GameSummary> matches = new ArrayList<>();
        for (GameSummary game : games) {
            if (game.whiteRatingDiff() != null || game.blackRatingDiff() != null) {
                matches.add(game);
            }
        }
        return matches;
    }
}
