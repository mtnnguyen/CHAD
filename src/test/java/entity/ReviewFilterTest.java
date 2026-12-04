package entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class ReviewFilterTest {

    private static GameSummary game(
            String white,
            String black,
            String result,
            Integer whiteDiff,
            Integer blackDiff) {
        return new GameSummary(white, black, "Rated Blitz", "2026.11.01", result, whiteDiff, blackDiff, "");
    }

    @Test
    void returnsWhiteAndBlackRatingDiffs() {
        GameSummary g = game("Alice", "Bob", "1-0", 12, -10);

        assertEquals(12, ReviewFilter.whiteRatingDiff(g));
        assertEquals(-10, ReviewFilter.blackRatingDiff(g));
    }

    @Test
    void returnsNullWhenRatingDiffsAreMissing() {
        GameSummary g = new GameSummary("Alice", "Bob", "Casual", "2026.11.01", "1-0", "");

        assertNull(ReviewFilter.whiteRatingDiff(g));
        assertNull(ReviewFilter.blackRatingDiff(g));
    }

    @Test
    void ratingDiffForMatchesWhiteAndBlackCaseInsensitively() {
        GameSummary g = game("Alice", "Bob", "0-1", -8, 9);

        assertEquals(-8, ReviewFilter.ratingDiffFor(g, "alice"));
        assertEquals(9, ReviewFilter.ratingDiffFor(g, "BOB"));
    }

    @Test
    void ratingDiffForReturnsNullForNonParticipantOrBlankUsername() {
        GameSummary g = game("Alice", "Bob", "1-0", 7, -7);

        assertNull(ReviewFilter.ratingDiffFor(g, "Charlie"));
        assertNull(ReviewFilter.ratingDiffFor(g, null));
        assertNull(ReviewFilter.ratingDiffFor(g, "   "));
    }

    @Test
    void gamesToReviewFiltersLossesAndSortsByEloLostDescending() {
        GameSummary smallLossAsWhite = game("Alice", "Bob", "0-1", -4, 5);
        GameSummary bigLossAsBlack = game("Charlie", "Alice", "1-0", 16, -18);
        GameSummary mediumLossAsBlack = game("Dana", "Alice", "1-0", 11, -11);
        GameSummary winAsWhite = game("Alice", "Eve", "1-0", 9, -9);
        GameSummary zeroDiffDraw = game("Alice", "Frank", "1/2-1/2", 0, 0);
        GameSummary missingDiff = game("Alice", "Grace", "0-1", null, null);
        GameSummary otherPlayers = game("Bob", "Charlie", "1-0", 10, -25);

        List<GameSummary> review = ReviewFilter.gamesToReview(List.of(
                smallLossAsWhite,
                winAsWhite,
                bigLossAsBlack,
                zeroDiffDraw,
                mediumLossAsBlack,
                missingDiff,
                otherPlayers), "Alice");

        assertEquals(List.of(bigLossAsBlack, mediumLossAsBlack, smallLossAsWhite), review);
    }

    @Test
    void gamesToReviewTrimsAndIgnoresCaseInUsername() {
        GameSummary loss = game("Alice", "Bob", "0-1", -12, 12);

        List<GameSummary> review = ReviewFilter.gamesToReview(List.of(loss), "  aLiCe  ");

        assertEquals(List.of(loss), review);
    }

    @Test
    void gamesToReviewReturnsEmptyForEmptyInputOrBlankUsername() {
        GameSummary loss = game("Alice", "Bob", "0-1", -12, 12);

        assertTrue(ReviewFilter.gamesToReview(List.of(), "Alice").isEmpty());
        assertTrue(ReviewFilter.gamesToReview(List.of(loss), null).isEmpty());
        assertTrue(ReviewFilter.gamesToReview(List.of(loss), "   ").isEmpty());
    }

    @Test
    void gamesToReviewReturnsEmptyWhenNoEloWasLost() {
        List<GameSummary> games = List.of(
                game("Alice", "Bob", "1-0", 10, -10),
                game("Charlie", "Alice", "0-1", -8, 8),
                game("Alice", "Dana", "1/2-1/2", 0, 0));

        assertTrue(ReviewFilter.gamesToReview(games, "Alice").isEmpty());
    }

    @Test
    void availablePlayersReturnsSortedDistinctNamesIgnoringPlaceholders() {
        List<GameSummary> games = List.of(
                game("Charlie", "Alice", "1-0", 8, -8),
                game("alice", "Bob", "0-1", -5, 5),
                game("?", "   ", "*", null, null));

        assertEquals(List.of("Alice", "Bob", "Charlie"), ReviewFilter.availablePlayers(games));
    }
}
