package interface_adapter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import entity.GameSummary;
import use_case.LibraryInputBoundary;
import use_case.LibrarySearchRequestModel;

/**
 * Tests that the library controller only forwards each action to the input boundary.
 * The recording fake shows the controller does not depend on the gateway or the search logic.
 */
class LibraryControllerTest {

    private final RecordingInteractor interactor = new RecordingInteractor();
    private final GameSummary game =
            new GameSummary("Magnus Carlsen", "Hikaru Nakamura", "Test Event", "2024.01.01", "1-0", "pgn-1");
    private LibraryController controller;

    @BeforeEach
    void setUp() {
        controller = new LibraryController(interactor);
    }

    @Test
    void searchBuildsARequestModelFromItsArguments() {
        controller.search(List.of(game), "magnus", true);

        LibrarySearchRequestModel request = interactor.searchRequest;
        assertEquals(List.of(game), request.games());
        assertEquals("magnus", request.query());
        assertEquals(true, request.bookmarkedOnly());
    }

    @Test
    void toggleBookmarkIsForwarded() {
        controller.toggleBookmark(game);

        assertEquals(List.of("toggleBookmark"), interactor.calls);
        assertSame(game, interactor.game);
    }

    @Test
    void noteActionsAreForwarded() {
        controller.loadNote(game);
        controller.saveNote(game, "Sharp line");

        assertEquals(List.of("loadNote", "saveNote"), interactor.calls);
        assertEquals("Sharp line", interactor.text);
    }

    @Test
    void reviewActionsAreForwarded() {
        controller.loadReview(game);
        controller.setReviewed(game, true);
        controller.setReview(game, "Missed a fork");

        assertEquals(List.of("loadReview", "setReviewed", "setReview"), interactor.calls);
        assertEquals(true, interactor.reviewed);
        assertEquals("Missed a fork", interactor.text);
    }

    @Test
    void loadWarningIsForwarded() {
        controller.loadWarning();

        assertEquals(List.of("loadWarning"), interactor.calls);
    }

    /** Records what the controller calls. */
    private static final class RecordingInteractor implements LibraryInputBoundary {

        private final List<String> calls = new ArrayList<>();
        private LibrarySearchRequestModel searchRequest;
        private GameSummary game;
        private String text;
        private boolean reviewed;

        @Override
        public void search(LibrarySearchRequestModel request) {
            calls.add("search");
            searchRequest = request;
        }

        @Override
        public void toggleBookmark(GameSummary target) {
            calls.add("toggleBookmark");
            game = target;
        }

        @Override
        public void loadNote(GameSummary target) {
            calls.add("loadNote");
        }

        @Override
        public void saveNote(GameSummary target, String note) {
            calls.add("saveNote");
            text = note;
        }

        @Override
        public void loadReview(GameSummary target) {
            calls.add("loadReview");
        }

        @Override
        public void setReviewed(GameSummary target, boolean value) {
            calls.add("setReviewed");
            reviewed = value;
        }

        @Override
        public void setReview(GameSummary target, String review) {
            calls.add("setReview");
            text = review;
        }

        @Override
        public void loadWarning() {
            calls.add("loadWarning");
        }
    }
}
