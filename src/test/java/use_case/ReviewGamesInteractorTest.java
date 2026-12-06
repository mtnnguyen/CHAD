package use_case;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import entity.GameSummary;

class ReviewGamesInteractorTest {

    private static GameSummary game(
            String white, String black, String result, Integer whiteDiff, Integer blackDiff, String pgn) {
        return new GameSummary(white, black, "Rated Blitz", "2026.11.01", result, whiteDiff, blackDiff, pgn);
    }

    @Test
    void executeReturnsLossesSortedDescendingWithPersistedReviewState() throws IOException {
        FakeLibraryGateway library = new FakeLibraryGateway();
        GameSummary smallLoss = game("Alice", "Bob", "0-1", -4, 4, "g1");
        GameSummary bigLoss = game("Charlie", "Alice", "1-0", 15, -15, "g2");
        GameSummary win = game("Alice", "Dana", "1-0", 10, -10, "g3");
        library.setReviewed(bigLoss, true);
        library.setReview(bigLoss, "Missed fork on move 14");

        CapturingPresenter presenter = new CapturingPresenter();
        ReviewGamesInteractor interactor = new ReviewGamesInteractor(library, presenter);

        interactor.execute(new ReviewGamesRequestModel(List.of(smallLoss, win, bigLoss), " Alice ", false));

        assertNull(presenter.error);
        assertEquals("Alice", presenter.response.username());
        assertEquals(2, presenter.response.totalReviewGames());
        assertEquals(2, presenter.response.items().size());

        ReviewGamesResponseModel.ReviewItem first = presenter.response.items().get(0);
        assertEquals(bigLoss, first.game());
        assertTrue(first.reviewed());
        assertEquals(15, first.eloLost());
        assertEquals("Missed fork on move 14", first.review());

        ReviewGamesResponseModel.ReviewItem second = presenter.response.items().get(1);
        assertEquals(smallLoss, second.game());
        assertFalse(second.reviewed());
        assertEquals(4, second.eloLost());
        assertEquals("", second.review());
    }

    @Test
    void executeFiltersOutReviewedGamesWhenUnreviewedOnlyIsTrue() throws IOException {
        FakeLibraryGateway library = new FakeLibraryGateway();
        GameSummary reviewedLoss = game("Alice", "Bob", "0-1", -12, 12, "g1");
        GameSummary unreviewedLoss = game("Alice", "Charlie", "0-1", -6, 6, "g2");
        library.setReviewed(reviewedLoss, true);

        CapturingPresenter presenter = new CapturingPresenter();
        ReviewGamesInteractor interactor = new ReviewGamesInteractor(library, presenter);

        interactor.execute(new ReviewGamesRequestModel(List.of(reviewedLoss, unreviewedLoss), "Alice", true));

        assertEquals(2, presenter.response.totalReviewGames());
        assertEquals(1, presenter.response.items().size());
        assertEquals(unreviewedLoss, presenter.response.items().get(0).game());
    }

    @Test
    void setReviewedAndSetReviewPersistAndRefreshResponse() {
        FakeLibraryGateway library = new FakeLibraryGateway();
        GameSummary loss = game("Alice", "Bob", "0-1", -9, 9, "g1");
        ReviewGamesRequestModel refresh = new ReviewGamesRequestModel(List.of(loss), "Alice", false);

        CapturingPresenter presenter = new CapturingPresenter();
        ReviewGamesInteractor interactor = new ReviewGamesInteractor(library, presenter);

        interactor.setReviewed(loss, true, refresh);
        assertTrue(library.isReviewed(loss));
        assertTrue(presenter.response.items().get(0).reviewed());

        interactor.setReview(loss, "Blundered queen", refresh);
        assertEquals("Blundered queen", library.reviewFor(loss));
        assertEquals("Blundered queen", presenter.response.items().get(0).review());
    }

    @Test
    void saveFailureCallsPresentError() {
        FakeLibraryGateway library = new FakeLibraryGateway();
        library.failOnSave = true;
        GameSummary loss = game("Alice", "Bob", "0-1", -9, 9, "g1");
        ReviewGamesRequestModel refresh = new ReviewGamesRequestModel(List.of(loss), "Alice", false);

        CapturingPresenter presenter = new CapturingPresenter();
        ReviewGamesInteractor interactor = new ReviewGamesInteractor(library, presenter);

        interactor.setReviewed(loss, true, refresh);
        assertTrue(presenter.error.contains("disk full"));
    }

    private static final class CapturingPresenter implements ReviewGamesOutputBoundary {
        ReviewGamesResponseModel response;
        String error;

        @Override
        public void present(ReviewGamesResponseModel response) {
            this.response = response;
        }

        @Override
        public void presentError(String errorMessage) {
            this.error = errorMessage;
        }
    }

    private static final class FakeLibraryGateway implements LibraryGateway {
        private final Map<GameSummary, Boolean> reviewed = new HashMap<>();
        private final Map<GameSummary, String> reviews = new HashMap<>();
        boolean failOnSave;

        @Override
        public boolean isBookmarked(GameSummary game) {
            return false;
        }

        @Override
        public String noteFor(GameSummary game) {
            return "";
        }

        @Override
        public void setBookmarked(GameSummary game, boolean bookmarked) {
        }

        @Override
        public void setNote(GameSummary game, String note) {
        }

        @Override
        public boolean isReviewed(GameSummary game) {
            return reviewed.getOrDefault(game, false);
        }

        @Override
        public String reviewFor(GameSummary game) {
            return reviews.getOrDefault(game, "");
        }

        @Override
        public void setReviewed(GameSummary game, boolean value) throws IOException {
            if (failOnSave) {
                throw new IOException("disk full");
            }
            reviewed.put(game, value);
        }

        @Override
        public void setReview(GameSummary game, String review) throws IOException {
            if (failOnSave) {
                throw new IOException("disk full");
            }
            reviews.put(game, review == null ? "" : review.strip());
        }

        @Override
        public String loadWarning() {
            return "";
        }
    }
}
