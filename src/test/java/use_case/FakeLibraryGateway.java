package use_case;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import entity.GameSummary;

/**
 * In-memory stand-in for the saved library file, shared by the Library tests.
 * Set {@link #failSavesWith} to make every change fail the way a full disk would.
 */
public class FakeLibraryGateway implements LibraryGateway {

    public String failSavesWith;
    public String warning = "";

    private final Map<String, Boolean> bookmarks = new HashMap<>();
    private final Map<String, String> notes = new HashMap<>();
    private final Map<String, Boolean> reviewed = new HashMap<>();
    private final Map<String, String> reviews = new HashMap<>();

    @Override
    public boolean isBookmarked(GameSummary game) {
        return bookmarks.getOrDefault(game.pgn(), false);
    }

    @Override
    public String noteFor(GameSummary game) {
        return notes.getOrDefault(game.pgn(), "");
    }

    @Override
    public void setBookmarked(GameSummary game, boolean bookmarked) throws IOException {
        failIfRequested();
        bookmarks.put(game.pgn(), bookmarked);
    }

    @Override
    public void setNote(GameSummary game, String note) throws IOException {
        failIfRequested();
        notes.put(game.pgn(), note == null ? "" : note.strip());
    }

    @Override
    public boolean isReviewed(GameSummary game) {
        return reviewed.getOrDefault(game.pgn(), false);
    }

    @Override
    public String reviewFor(GameSummary game) {
        return reviews.getOrDefault(game.pgn(), "");
    }

    @Override
    public void setReviewed(GameSummary game, boolean value) throws IOException {
        failIfRequested();
        reviewed.put(game.pgn(), value);
    }

    @Override
    public void setReview(GameSummary game, String review) throws IOException {
        failIfRequested();
        reviews.put(game.pgn(), review == null ? "" : review.strip());
    }

    @Override
    public String loadWarning() {
        return warning;
    }

    private void failIfRequested() throws IOException {
        if (failSavesWith != null) {
            throw new IOException(failSavesWith);
        }
    }
}
