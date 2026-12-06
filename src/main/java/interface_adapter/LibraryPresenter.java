package interface_adapter;

import java.util.ArrayList;
import java.util.List;

import use_case.LibraryGamesResponseModel;
import use_case.LibraryOutputBoundary;
import use_case.LibraryReviewResponseModel;
import use_case.LibrarySaveResponseModel;

/**
 * Turns the Library use cases' plain results into what the screens show: table rows, notes, review
 * state, and a ready-to-show message when a change could not be saved.
 */
public final class LibraryPresenter implements LibraryOutputBoundary {

    static final String SAVE_ERROR_PREFIX = "Could not save your library:\n";

    private final LibraryViewModel viewModel;

    public LibraryPresenter(LibraryViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void presentGames(LibraryGamesResponseModel response) {
        List<GameRow> rows = new ArrayList<>();
        for (LibraryGamesResponseModel.Entry entry : response.games()) {
            rows.add(new GameRow(entry.game(), entry.bookmarked(), entry.note()));
        }
        viewModel.setGames(rows, response.bookmarkedCount());
    }

    @Override
    public void presentNote(String note) {
        viewModel.setNote(note == null ? "" : note);
    }

    @Override
    public void presentReview(LibraryReviewResponseModel response) {
        viewModel.setReview(response.reviewed(), response.review() == null ? "" : response.review());
    }

    @Override
    public void presentWarning(String warning) {
        viewModel.setWarning(warning == null ? "" : warning);
    }

    @Override
    public void presentSaveResult(LibrarySaveResponseModel response) {
        viewModel.setSaveError(response.saved() ? "" : SAVE_ERROR_PREFIX + response.error());
    }
}
