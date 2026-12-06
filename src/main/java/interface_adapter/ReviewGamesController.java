package interface_adapter;

import entity.GameSummary;
import use_case.ReviewGamesInputBoundary;
import use_case.ReviewGamesRequestModel;

import java.util.List;

/** Receives the view's review actions and forwards them to the Review Games use case. */
public class ReviewGamesController {

    private final ReviewGamesInputBoundary interactor;

    public ReviewGamesController(ReviewGamesInputBoundary interactor) {
        this.interactor = interactor;
    }

    public List<String> availablePlayers(List<GameSummary> games) {
        return interactor.availablePlayers(games);
    }

    public void load(List<GameSummary> games, String username, boolean unreviewedOnly) {
        interactor.execute(new ReviewGamesRequestModel(games, username, unreviewedOnly));
    }

    public void setReviewed(
            GameSummary game,
            boolean reviewed,
            List<GameSummary> games,
            String username,
            boolean unreviewedOnly) {
        interactor.setReviewed(game, reviewed, new ReviewGamesRequestModel(games, username, unreviewedOnly));
    }

    public void setReview(
            GameSummary game,
            String review,
            List<GameSummary> games,
            String username,
            boolean unreviewedOnly) {
        interactor.setReview(game, review, new ReviewGamesRequestModel(games, username, unreviewedOnly));
    }
}
