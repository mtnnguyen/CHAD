package use_case;

/** What the Library use cases call to hand results outward; the presenter implements it. */
public interface LibraryOutputBoundary {

    void presentGames(LibraryGamesResponseModel response);

    void presentNote(String note);

    void presentReview(LibraryReviewResponseModel response);

    void presentWarning(String warning);

    void presentSaveResult(LibrarySaveResponseModel response);
}
