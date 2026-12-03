package interface_adapter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import entity.GameSummary;
import use_case.ReviewGamesInputBoundary;
import use_case.ReviewGamesRequestModel;

class ReviewGamesControllerTest {

    @Test
    void forwardsLoadAndUpdateCallsToInputBoundary() {
        CapturingBoundary boundary = new CapturingBoundary();
        ReviewGamesController controller = new ReviewGamesController(boundary);
        GameSummary g = new GameSummary("Alice", "Bob", "Blitz", "2026.11.01", "0-1", -10, 10, "pgn");

        controller.load(List.of(g), "Alice", true);
        assertEquals("Alice", boundary.lastRequest.username());
        assertTrue(boundary.lastRequest.unreviewedOnly());

        controller.setReviewed(g, true, List.of(g), "Alice", false);
        assertEquals(g, boundary.lastReviewedGame);
        assertTrue(boundary.lastReviewedValue);

        controller.setReview(g, "Check move 20", List.of(g), "Alice", false);
        assertEquals(g, boundary.lastReviewGame);
        assertEquals("Check move 20", boundary.lastReviewText);
    }

    private static final class CapturingBoundary implements ReviewGamesInputBoundary {
        ReviewGamesRequestModel lastRequest;
        GameSummary lastReviewedGame;
        boolean lastReviewedValue;
        GameSummary lastReviewGame;
        String lastReviewText;

        @Override
        public List<String> availablePlayers(List<GameSummary> games) {
            return List.of("Alice", "Bob");
        }

        @Override
        public void execute(ReviewGamesRequestModel request) {
            this.lastRequest = request;
        }

        @Override
        public void setReviewed(GameSummary game, boolean reviewed, ReviewGamesRequestModel refreshRequest) {
            this.lastReviewedGame = game;
            this.lastReviewedValue = reviewed;
            this.lastRequest = refreshRequest;
        }

        @Override
        public void setReview(GameSummary game, String review, ReviewGamesRequestModel refreshRequest) {
            this.lastReviewGame = game;
            this.lastReviewText = review;
            this.lastRequest = refreshRequest;
        }
    }
}
