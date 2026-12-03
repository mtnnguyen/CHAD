package use_case;

import entity.GameSummary;
import entity.ReviewFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Review Games use case: finds games where the player lost Elo (largest loss first),
 * attaches persisted reviewed/review state, and persists updates via {@link LibraryGateway}.
 */
public class ReviewGamesInteractor implements ReviewGamesInputBoundary {

    private final LibraryGateway library;
    private final ReviewGamesOutputBoundary outputBoundary;

    public ReviewGamesInteractor(LibraryGateway library, ReviewGamesOutputBoundary outputBoundary) {
        this.library = library;
        this.outputBoundary = outputBoundary;
    }

    @Override
    public List<String> availablePlayers(List<GameSummary> games) {
        return ReviewFilter.availablePlayers(games);
    }

    @Override
    public void execute(ReviewGamesRequestModel request) {
        String trimmed = request.username() == null ? "" : request.username().strip();
        List<GameSummary> allReviewGames = ReviewFilter.gamesToReview(request.games(), trimmed);

        List<ReviewGamesResponseModel.ReviewItem> items = new ArrayList<>();
        for (GameSummary game : allReviewGames) {
            boolean reviewed = library.isReviewed(game);
            if (request.unreviewedOnly() && reviewed) {
                continue;
            }
            int eloLost = Math.abs(ReviewFilter.ratingDiffFor(game, trimmed));
            items.add(new ReviewGamesResponseModel.ReviewItem(
                    game,
                    reviewed,
                    eloLost,
                    library.reviewFor(game)));
        }

        outputBoundary.present(new ReviewGamesResponseModel(
                trimmed,
                items,
                allReviewGames.size(),
                request.unreviewedOnly()));
    }

    @Override
    public void setReviewed(GameSummary game, boolean reviewed, ReviewGamesRequestModel refreshRequest) {
        try {
            library.setReviewed(game, reviewed);
            execute(refreshRequest);
        }
        catch (IOException ex) {
            outputBoundary.presentError("Could not save your library:\n" + ex.getMessage());
        }
    }

    @Override
    public void setReview(GameSummary game, String review, ReviewGamesRequestModel refreshRequest) {
        try {
            library.setReview(game, review);
            execute(refreshRequest);
        }
        catch (IOException ex) {
            outputBoundary.presentError("Could not save your library:\n" + ex.getMessage());
        }
    }
}
