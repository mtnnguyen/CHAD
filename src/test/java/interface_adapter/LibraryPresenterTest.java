package interface_adapter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import entity.GameSummary;
import use_case.LibraryGamesResponseModel;
import use_case.LibraryReviewResponseModel;
import use_case.LibrarySaveResponseModel;

class LibraryPresenterTest {

    private final LibraryViewModel viewModel = new LibraryViewModel();
    private final LibraryPresenter presenter = new LibraryPresenter(viewModel);

    private static GameSummary game(String white, String pgn) {
        return new GameSummary(white, "Opponent", "Test Event", "2024.01.01", "1-0", pgn);
    }

    @Test
    void viewModelStartsEmpty() {
        assertTrue(viewModel.getRows().isEmpty());
        assertEquals(0, viewModel.getBookmarkedCount());
        assertEquals("", viewModel.getNote());
        assertFalse(viewModel.isReviewed());
        assertEquals("", viewModel.getReview());
        assertEquals("", viewModel.getWarning());
        assertEquals("", viewModel.getSaveError());
    }

    @Test
    void gamesBecomeTableRowsInOrder() {
        GameSummary first = game("Magnus Carlsen", "pgn-1");
        GameSummary second = game("Judit Polgar", "pgn-2");

        presenter.presentGames(new LibraryGamesResponseModel(List.of(
                new LibraryGamesResponseModel.Entry(first, true, "Sharp line"),
                new LibraryGamesResponseModel.Entry(second, false, "")), 1));

        assertEquals(List.of(new GameRow(first, true, "Sharp line"), new GameRow(second, false, "")),
                viewModel.getRows());
        assertEquals(1, viewModel.getBookmarkedCount());
    }

    @Test
    void presentingNoGamesClearsTheRows() {
        presenter.presentGames(new LibraryGamesResponseModel(List.of(
                new LibraryGamesResponseModel.Entry(game("Magnus Carlsen", "pgn-1"), false, "")), 0));

        presenter.presentGames(new LibraryGamesResponseModel(List.of(), 3));

        assertTrue(viewModel.getRows().isEmpty());
        assertEquals(3, viewModel.getBookmarkedCount());
    }

    @Test
    void noteIsShownAsGiven() {
        presenter.presentNote("Sharp line");

        assertEquals("Sharp line", viewModel.getNote());
    }

    @Test
    void missingNoteBecomesEmptyText() {
        presenter.presentNote(null);

        assertEquals("", viewModel.getNote());
    }

    @Test
    void reviewStateIsShown() {
        presenter.presentReview(new LibraryReviewResponseModel(true, "Missed a fork"));

        assertTrue(viewModel.isReviewed());
        assertEquals("Missed a fork", viewModel.getReview());
    }

    @Test
    void missingReviewTextBecomesEmptyText() {
        presenter.presentReview(new LibraryReviewResponseModel(false, null));

        assertEquals("", viewModel.getReview());
    }

    @Test
    void warningIsShownAndMissingWarningBecomesEmptyText() {
        presenter.presentWarning("Could not read saved notes (bad file).");

        assertEquals("Could not read saved notes (bad file).", viewModel.getWarning());

        presenter.presentWarning(null);

        assertEquals("", viewModel.getWarning());
    }

    @Test
    void savedChangeLeavesNoError() {
        presenter.presentSaveResult(new LibrarySaveResponseModel(false, "disk full"));

        presenter.presentSaveResult(new LibrarySaveResponseModel(true, ""));

        assertEquals("", viewModel.getSaveError());
    }

    @Test
    void failedSaveBecomesAReadyToShowMessage() {
        presenter.presentSaveResult(new LibrarySaveResponseModel(false, "disk full"));

        assertEquals("Could not save your library:\ndisk full", viewModel.getSaveError());
    }
}
