package interface_adapter;

import java.util.List;

import entity.GameSummary;
import use_case.LibraryInputBoundary;
import use_case.LibrarySearchRequestModel;

/**
 * Handles the library screen's search, bookmark, note and review actions by passing them to the
 * Library use cases. Results come back through the presenter into the {@link LibraryViewModel}.
 */
public final class LibraryController {

    private final LibraryInputBoundary interactor;

    public LibraryController(LibraryInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void search(List<GameSummary> games, String query, boolean bookmarkedOnly) {
        interactor.search(new LibrarySearchRequestModel(games, query, bookmarkedOnly));
    }

    public void toggleBookmark(GameSummary game) {
        interactor.toggleBookmark(game);
    }

    public void loadNote(GameSummary game) {
        interactor.loadNote(game);
    }

    public void saveNote(GameSummary game, String note) {
        interactor.saveNote(game, note);
    }

    public void loadReview(GameSummary game) {
        interactor.loadReview(game);
    }

    public void setReviewed(GameSummary game, boolean reviewed) {
        interactor.setReviewed(game, reviewed);
    }

    public void setReview(GameSummary game, String review) {
        interactor.setReview(game, review);
    }

    public void loadWarning() {
        interactor.loadWarning();
    }
}
