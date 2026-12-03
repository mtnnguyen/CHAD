package interface_adapter;

import entity.GameSummary;
import use_case.GameSearch;
import use_case.LibraryGateway;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles the library screen's search, bookmark and note actions.
 * The view only renders the rows this controller returns.
 */
public final class LibraryController {

    private final LibraryGateway library;

    public LibraryController(LibraryGateway library) {
        this.library = library;
    }

    /**
     * Returns the games that match the query and bookmark filter, plus the
     * total number of bookmarked games in the library.
     */
    public Snapshot search(List<GameSummary> games, String query, boolean bookmarkedOnly) {
        List<GameRow> rows = new ArrayList<>();
        int bookmarkedCount = 0;

        for (GameSummary game : games) {
            boolean bookmarked = library.isBookmarked(game);
            if (bookmarked) {
                bookmarkedCount++;
            }
            if (!GameSearch.matches(game, query)) {
                continue;
            }
            if (bookmarkedOnly && !bookmarked) {
                continue;
            }
            rows.add(new GameRow(game, bookmarked, library.noteFor(game)));
        }

        return new Snapshot(List.copyOf(rows), bookmarkedCount);
    }

    public String noteFor(GameSummary game) {
        return library.noteFor(game);
    }

    public void toggleBookmark(GameSummary game) throws IOException {
        library.setBookmarked(game, !library.isBookmarked(game));
    }

    public void saveNote(GameSummary game, String note) throws IOException {
        library.setNote(game, note);
    }

    public boolean isReviewed(GameSummary game) {
        return library.isReviewed(game);
    }

    public String reviewFor(GameSummary game) {
        return library.reviewFor(game);
    }

    public void setReviewed(GameSummary game, boolean reviewed) throws IOException {
        library.setReviewed(game, reviewed);
    }

    public void setReview(GameSummary game, String review) throws IOException {
        library.setReview(game, review);
    }

    public String loadWarning() {
        return library.loadWarning();
    }

    /** The rows to show and the number of bookmarked games. */
    public record Snapshot(List<GameRow> rows, int bookmarkedCount) {
    }
}
