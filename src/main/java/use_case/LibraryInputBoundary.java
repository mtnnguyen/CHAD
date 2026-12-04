package use_case;

import entity.GameSummary;

/**
 * What the controller calls to run the Library use cases (search, bookmarks, notes and reviews).
 * Results go to the {@link LibraryOutputBoundary}.
 */
public interface LibraryInputBoundary {

    void search(LibrarySearchRequestModel request);

    void toggleBookmark(GameSummary game);

    void loadNote(GameSummary game);

    void saveNote(GameSummary game, String note);

    void loadReview(GameSummary game);

    void setReviewed(GameSummary game, boolean reviewed);

    void setReview(GameSummary game, String review);

    void loadWarning();
}
