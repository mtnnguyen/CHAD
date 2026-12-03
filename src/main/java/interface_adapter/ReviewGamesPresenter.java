package interface_adapter;

import entity.GameSummary;
import use_case.ReviewGamesOutputBoundary;
import use_case.ReviewGamesResponseModel;

import java.util.ArrayList;
import java.util.List;

/**
 * Turns the Review Games use case's plain results into display rows and status/error messages
 * for {@link ReviewGamesViewModel}.
 */
public class ReviewGamesPresenter implements ReviewGamesOutputBoundary {

    private final ReviewGamesViewModel viewModel;

    public ReviewGamesPresenter(ReviewGamesViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void present(ReviewGamesResponseModel response) {
        if (response.totalReviewGames() == 0) {
            viewModel.update(
                    response.username(),
                    List.of(),
                    0,
                    response.unreviewedOnly(),
                    "No games with Elo lost found for \"" + response.username() + "\".");
            return;
        }

        List<ReviewGameRow> rows = new ArrayList<>();
        List<ReviewGamesResponseModel.ReviewItem> items = response.items();
        for (int i = 0; i < items.size(); i++) {
            ReviewGamesResponseModel.ReviewItem item = items.get(i);
            GameSummary game = item.game();
            rows.add(new ReviewGameRow(
                    i + 1,
                    game,
                    item.reviewed(),
                    item.eloLost(),
                    game.white(),
                    game.black(),
                    game.result(),
                    game.date(),
                    game.event(),
                    item.review()));
        }

        String message = rows.size() + " of " + response.totalReviewGames() + " game(s) shown";
        viewModel.update(
                response.username(),
                rows,
                response.totalReviewGames(),
                response.unreviewedOnly(),
                message);
    }

    @Override
    public void presentError(String errorMessage) {
        viewModel.updateError(errorMessage);
    }
}
