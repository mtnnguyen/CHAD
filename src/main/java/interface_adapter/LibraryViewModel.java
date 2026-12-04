package interface_adapter;

import java.util.List;

/**
 * What the library screens show: the table rows, the bookmark count, the note and review for the
 * game being edited, any load warning, and the message to show if a change could not be saved.
 */
public final class LibraryViewModel {

    private List<GameRow> rows = List.of();
    private int bookmarkedCount;
    private String note = "";
    private boolean reviewed;
    private String review = "";
    private String warning = "";
    private String saveError = "";

    public List<GameRow> getRows() {
        return rows;
    }

    public int getBookmarkedCount() {
        return bookmarkedCount;
    }

    public String getNote() {
        return note;
    }

    public boolean isReviewed() {
        return reviewed;
    }

    public String getReview() {
        return review;
    }

    public String getWarning() {
        return warning;
    }

    /** The message to show after a failed save, or an empty string if the last change was saved. */
    public String getSaveError() {
        return saveError;
    }

    public void setGames(List<GameRow> newRows, int newBookmarkedCount) {
        this.rows = List.copyOf(newRows);
        this.bookmarkedCount = newBookmarkedCount;
    }

    public void setNote(String newNote) {
        this.note = newNote;
    }

    public void setReview(boolean newReviewed, String newReview) {
        this.reviewed = newReviewed;
        this.review = newReview;
    }

    public void setWarning(String newWarning) {
        this.warning = newWarning;
    }

    public void setSaveError(String newSaveError) {
        this.saveError = newSaveError;
    }
}
