package use_case;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import entity.GameSummary;

/**
 * Tests for the Library use cases. A fake gateway and a recording output boundary show that the
 * interactor depends on neither the library file nor the presenter.
 */
class LibraryInteractorTest {

    private final FakeLibraryGateway library = new FakeLibraryGateway();
    private final RecordingOutput output = new RecordingOutput();
    private LibraryInteractor interactor;

    private final GameSummary carlsen = game("Magnus Carlsen", "Hikaru Nakamura", "pgn-1");
    private final GameSummary polgar = game("Judit Polgar", "Boris Spassky", "pgn-2");

    private static GameSummary game(String white, String black, String pgn) {
        return new GameSummary(white, black, "Test Event", "2024.01.01", "1-0", pgn);
    }

    @BeforeEach
    void setUp() {
        interactor = new LibraryInteractor(library, output);
    }

    private List<GameSummary> shownGames() {
        return output.games.games().stream().map(LibraryGamesResponseModel.Entry::game).toList();
    }

    // ---------- search ----------

    @Test
    void searchMatchesByPlayer() {
        interactor.search(new LibrarySearchRequestModel(List.of(carlsen, polgar), "magnus", false));

        assertEquals(List.of(carlsen), shownGames());
    }

    @Test
    void blankSearchShowsEveryGame() {
        interactor.search(new LibrarySearchRequestModel(List.of(carlsen, polgar), "  ", false));

        assertEquals(List.of(carlsen, polgar), shownGames());
    }

    @Test
    void bookmarkedOnlyKeepsOnlyBookmarkedGames() {
        interactor.toggleBookmark(polgar);

        interactor.search(new LibrarySearchRequestModel(List.of(carlsen, polgar), "", true));

        assertEquals(List.of(polgar), shownGames());
        assertTrue(output.games.games().get(0).bookmarked());
    }

    @Test
    void bookmarkedCountIncludesGamesHiddenBySearch() {
        interactor.toggleBookmark(polgar);

        interactor.search(new LibrarySearchRequestModel(List.of(carlsen, polgar), "magnus", false));

        assertEquals(1, output.games.games().size());
        assertEquals(1, output.games.bookmarkedCount());
    }

    @Test
    void searchEntriesCarryTheSavedNote() {
        interactor.saveNote(carlsen, "Sharp line");

        interactor.search(new LibrarySearchRequestModel(List.of(carlsen), "", false));

        assertEquals("Sharp line", output.games.games().get(0).note());
    }

    @Test
    void searchWithNoMatchesPresentsAnEmptyListAndStillCountsBookmarks() {
        interactor.toggleBookmark(carlsen);

        interactor.search(new LibrarySearchRequestModel(List.of(carlsen), "nobody", false));

        assertTrue(output.games.games().isEmpty());
        assertEquals(1, output.games.bookmarkedCount());
    }

    // ---------- bookmarks ----------

    @Test
    void toggleBookmarkFlipsTheSavedStateAndReportsSuccess() {
        interactor.toggleBookmark(carlsen);

        assertTrue(library.isBookmarked(carlsen));
        assertTrue(output.save.saved());
        assertEquals("", output.save.error());

        interactor.toggleBookmark(carlsen);

        assertFalse(library.isBookmarked(carlsen));
    }

    @Test
    void failedBookmarkSaveIsReportedWithTheReason() {
        library.failSavesWith = "disk full";

        interactor.toggleBookmark(carlsen);

        assertFalse(output.save.saved());
        assertEquals("disk full", output.save.error());
        assertFalse(library.isBookmarked(carlsen));
    }

    @Test
    void failedSaveWithoutAMessageUsesADefaultReason() {
        LibraryGateway failing = new FakeLibraryGateway() {
            @Override
            public void setNote(GameSummary game, String note) throws IOException {
                throw new IOException();
            }
        };

        new LibraryInteractor(failing, output).saveNote(carlsen, "x");

        assertFalse(output.save.saved());
        assertEquals("Could not write the library.", output.save.error());
    }

    // ---------- notes ----------

    @Test
    void savedNoteCanBeLoadedAgain() {
        interactor.saveNote(carlsen, "  Sharp line  ");

        interactor.loadNote(carlsen);

        assertTrue(output.save.saved());
        assertEquals("Sharp line", output.note);
    }

    @Test
    void loadingANoteForAnUnnotedGamePresentsAnEmptyNote() {
        interactor.loadNote(carlsen);

        assertEquals("", output.note);
    }

    @Test
    void failedNoteSaveIsReported() {
        library.failSavesWith = "read-only file";

        interactor.saveNote(carlsen, "Sharp line");

        assertFalse(output.save.saved());
        assertEquals("read-only file", output.save.error());
    }

    // ---------- reviews ----------

    @Test
    void reviewStateIsSavedAndLoaded() {
        interactor.setReviewed(carlsen, true);
        interactor.setReview(carlsen, " Missed a fork ");

        interactor.loadReview(carlsen);

        assertTrue(output.review.reviewed());
        assertEquals("Missed a fork", output.review.review());
    }

    @Test
    void unreviewedGamePresentsDefaults() {
        interactor.loadReview(carlsen);

        assertFalse(output.review.reviewed());
        assertEquals("", output.review.review());
    }

    @Test
    void failedReviewSaveIsReported() {
        library.failSavesWith = "disk full";

        interactor.setReviewed(carlsen, true);

        assertFalse(output.save.saved());
        assertEquals("disk full", output.save.error());
    }

    // ---------- load warning ----------

    @Test
    void loadWarningPassesTheGatewayWarningOn() {
        library.warning = "Could not read saved notes (bad file).";

        interactor.loadWarning();

        assertEquals("Could not read saved notes (bad file).", output.warning);
    }

    /** Keeps whatever the interactor last presented so tests can look at it. */
    private static final class RecordingOutput implements LibraryOutputBoundary {

        private LibraryGamesResponseModel games = new LibraryGamesResponseModel(new ArrayList<>(), 0);
        private String note;
        private LibraryReviewResponseModel review;
        private String warning;
        private LibrarySaveResponseModel save;

        @Override
        public void presentGames(LibraryGamesResponseModel response) {
            this.games = response;
        }

        @Override
        public void presentNote(String newNote) {
            this.note = newNote;
        }

        @Override
        public void presentReview(LibraryReviewResponseModel response) {
            this.review = response;
        }

        @Override
        public void presentWarning(String newWarning) {
            this.warning = newWarning;
        }

        @Override
        public void presentSaveResult(LibrarySaveResponseModel response) {
            this.save = response;
        }
    }
}
