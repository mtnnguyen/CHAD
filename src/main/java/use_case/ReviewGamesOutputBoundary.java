package use_case;

/** What the Review Games use case calls to hand results outward; the presenter implements it. */
public interface ReviewGamesOutputBoundary {

    void present(ReviewGamesResponseModel response);

    void presentError(String errorMessage);
}
