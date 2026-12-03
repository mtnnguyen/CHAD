package interface_adapter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import entity.GameSummary;
import use_case.LibraryGateway;

/**
 * Tests for the library screen's search, bookmark and note actions.
 * The fake gateway shows that the controller does not depend on the file store.
 */
class LibraryControllerTest {

    private final FakeLibrary library = new FakeLibrary();
    private LibraryController controller;

    private static GameSummary game(String white, String black, String pgn) {
        return new GameSummary(white, black, "Test Event", "2024.01.01", "1-0", pgn);
    }

    @BeforeEach
    void setUp() {
        controller = new LibraryController(library);
    }

    @Test
    void searchMatchesByPlayer() {
        GameSummary carlsen = game("Magnus Carlsen", "Hikaru Nakamura", "pgn-1");
        GameSummary polgar = game("Judit Polgar", "Boris Spassky", "pgn-2");

        LibraryController.Snapshot snapshot =
                controller.search(List.of(carlsen, polgar), "magnus", false);

        assertEquals(List.of(carlsen), snapshot.rows().stream().map(GameRow::game).toList());
    }

    @Test
    void bookmarkedOnlyFilterKeepsOnlyBookmarkedGames() throws IOException {
        GameSummary carlsen = game("Magnus Carlsen", "Hikaru Nakamura", "pgn-1");
        GameSummary polgar = game("Judit Polgar", "Boris Spassky", "pgn-2");
        controller.toggleBookmark(polgar);

        LibraryController.Snapshot snapshot =
                controller.search(List.of(carlsen, polgar), "", true);

        assertEquals(List.of(polgar), snapshot.rows().stream().map(GameRow::game).toList());
    }

    @Test
    void bookmarkedCountIncludesGamesHiddenByTheSearch() throws IOException {
        GameSummary carlsen = game("Magnus Carlsen", "Hikaru Nakamura", "pgn-1");
        GameSummary polgar = game("Judit Polgar", "Boris Spassky", "pgn-2");
        controller.toggleBookmark(polgar);

        LibraryController.Snapshot snapshot =
                controller.search(List.of(carlsen, polgar), "magnus", false);

        assertEquals(1, snapshot.rows().size());
        assertEquals(1, snapshot.bookmarkedCount());
    }

    @Test
    void toggleBookmarkFlipsTheSavedState() throws IOException {
        GameSummary game = game("Magnus Carlsen", "Hikaru Nakamura", "pgn-1");

        controller.toggleBookmark(game);

        assertTrue(library.isBookmarked(game));

        controller.toggleBookmark(game);

        assertFalse(library.isBookmarked(game));
    }

    @Test
    void savedNoteIsShownOnTheRow() throws IOException {
        GameSummary game = game("Magnus Carlsen", "Hikaru Nakamura", "pgn-1");

        controller.saveNote(game, "  Sharp line  ");

        GameRow row = controller.search(List.of(game), "", false).rows().get(0);
        assertEquals("Sharp line", row.note());
    }

    /** In-memory stand-in for the saved library file. */
    private static final class FakeLibrary implements LibraryGateway {

        private final Map<String, Boolean> bookmarks = new HashMap<>();
        private final Map<String, String> notes = new HashMap<>();

        @Override
        public boolean isBookmarked(GameSummary game) {
            return bookmarks.getOrDefault(game.pgn(), false);
        }

        @Override
        public String noteFor(GameSummary game) {
            return notes.getOrDefault(game.pgn(), "");
        }

        @Override
        public void setBookmarked(GameSummary game, boolean bookmarked) {
            bookmarks.put(game.pgn(), bookmarked);
        }

        @Override
        public void setNote(GameSummary game, String note) {
            notes.put(game.pgn(), note == null ? "" : note.strip());
        }

        @Override
        public boolean isReviewed(GameSummary game) {
            return false;
        }

        @Override
        public String reviewFor(GameSummary game) {
            return "";
        }

        @Override
        public void setReviewed(GameSummary game, boolean reviewed) {
        }

        @Override
        public void setReview(GameSummary game, String review) {
        }

        @Override
        public String loadWarning() {
            return "";
        }
    }
}
