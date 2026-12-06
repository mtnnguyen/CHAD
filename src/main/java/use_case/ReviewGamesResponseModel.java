package use_case;

import entity.GameSummary;

import java.util.List;

/**
 * Plain results of the Review Games use case handed to the output boundary.
 *
 * @param username trimmed username that was queried
 * @param items reviewable games matching the current filter, sorted by Elo lost descending
 * @param totalReviewGames total number of games where the player lost Elo (before unreviewed-only filtering)
 * @param unreviewedOnly whether the unreviewed-only filter was active
 */
public record ReviewGamesResponseModel(
        String username,
        List<ReviewItem> items,
        int totalReviewGames,
        boolean unreviewedOnly) {

    public ReviewGamesResponseModel {
        items = List.copyOf(items);
    }

    /** A single game in the review list with its persisted review state. */
    public record ReviewItem(GameSummary game, boolean reviewed, int eloLost, String review) {
    }
}
