package use_case;

import entity.GameSummary;

/** What the controller calls to run the Review Games use case. */
public interface ReviewGamesInputBoundary {

    void execute(ReviewGamesRequestModel request);

    void setReviewed(GameSummary game, boolean reviewed, ReviewGamesRequestModel refreshRequest);

    void setReview(GameSummary game, String review, ReviewGamesRequestModel refreshRequest);
}
