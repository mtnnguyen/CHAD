package use_case;

import entity.GameSummary;

import java.util.List;

/** What the controller calls to run the Review Games use case. */
public interface ReviewGamesInputBoundary {

    List<String> availablePlayers(List<GameSummary> games);

    void execute(ReviewGamesRequestModel request);

    void setReviewed(GameSummary game, boolean reviewed, ReviewGamesRequestModel refreshRequest);

    void setReview(GameSummary game, String review, ReviewGamesRequestModel refreshRequest);
}
