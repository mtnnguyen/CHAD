package use_case;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import entity.GameSummary;

/**
 * Library use cases: search the saved games, and keep their bookmarks, notes and reviews. It talks
 * to the saved library only through {@link LibraryGateway} and reports back through
 * {@link LibraryOutputBoundary}.
 */
public final class LibraryInteractor implements LibraryInputBoundary {

    private static final String DEFAULT_SAVE_ERROR = "Could not write the library.";

    private final LibraryGateway library;
    private final LibraryOutputBoundary output;

    public LibraryInteractor(LibraryGateway library, LibraryOutputBoundary output) {
        this.library = library;
        this.output = output;
    }

    @Override
    public void search(LibrarySearchRequestModel request) {
        List<LibraryGamesResponseModel.Entry> entries = new ArrayList<>();
        int bookmarkedCount = 0;

        for (GameSummary game : request.games()) {
            boolean bookmarked = library.isBookmarked(game);
            if (bookmarked) {
                bookmarkedCount++;
            }
            if (!GameSearch.matches(game, request.query())) {
                continue;
            }
            if (request.bookmarkedOnly() && !bookmarked) {
                continue;
            }
            entries.add(new LibraryGamesResponseModel.Entry(game, bookmarked, library.noteFor(game)));
        }

        output.presentGames(new LibraryGamesResponseModel(entries, bookmarkedCount));
    }

    @Override
    public void toggleBookmark(GameSummary game) {
        save(() -> library.setBookmarked(game, !library.isBookmarked(game)));
    }

    @Override
    public void loadNote(GameSummary game) {
        output.presentNote(library.noteFor(game));
    }

    @Override
    public void saveNote(GameSummary game, String note) {
        save(() -> library.setNote(game, note));
    }

    @Override
    public void loadReview(GameSummary game) {
        output.presentReview(new LibraryReviewResponseModel(library.isReviewed(game), library.reviewFor(game)));
    }

    @Override
    public void setReviewed(GameSummary game, boolean reviewed) {
        save(() -> library.setReviewed(game, reviewed));
    }

    @Override
    public void setReview(GameSummary game, String review) {
        save(() -> library.setReview(game, review));
    }

    @Override
    public void loadWarning() {
        output.presentWarning(library.loadWarning());
    }

    /** Runs a change to the library and reports whether it was saved. */
    private void save(SaveAction action) {
        try {
            action.run();
            output.presentSaveResult(new LibrarySaveResponseModel(true, ""));
        }
        catch (IOException ex) {
            String reason = ex.getMessage() == null ? DEFAULT_SAVE_ERROR : ex.getMessage();
            output.presentSaveResult(new LibrarySaveResponseModel(false, reason));
        }
    }

    /** A change to the library that can fail with an IOException. */
    @FunctionalInterface
    private interface SaveAction {
        void run() throws IOException;
    }
}
