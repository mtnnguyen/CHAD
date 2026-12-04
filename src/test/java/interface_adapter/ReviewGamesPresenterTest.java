package interface_adapter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import org.junit.jupiter.api.Test;

import entity.GameSummary;
import use_case.ReviewGamesResponseModel;

class ReviewGamesPresenterTest {

    @Test
    void presentPopulatesViewModelRowsAndNotifiesListener() {
        ReviewGamesViewModel viewModel = new ReviewGamesViewModel();
        AtomicBoolean notified = new AtomicBoolean(false);
        viewModel.addPropertyChangeListener(evt -> {
            if (ReviewGamesViewModel.PROPERTY.equals(evt.getPropertyName())) {
                notified.set(true);
            }
        });

        ReviewGamesPresenter presenter = new ReviewGamesPresenter(viewModel);
        GameSummary g = new GameSummary("Alice", "Bob", "Blitz", "2026.11.01", "0-1", -14, 14, "pgn");

        presenter.present(new ReviewGamesResponseModel(
                "Alice",
                List.of(new ReviewGamesResponseModel.ReviewItem(g, false, 14, "Hang pawn")),
                1,
                false));

        assertTrue(notified.get());
        assertEquals("Alice", viewModel.getUsername());
        assertEquals(1, viewModel.getTotalGames());
        assertEquals(1, viewModel.getRows().size());

        ReviewGameRow row = viewModel.getRows().get(0);
        assertEquals(1, row.index());
        assertEquals(14, row.eloLost());
        assertEquals("Alice", row.white());
        assertEquals("Bob", row.black());
        assertEquals("Hang pawn", row.review());
    }

    @Test
    void presentSetsEmptyMessageWhenNoReviewGamesFound() {
        ReviewGamesViewModel viewModel = new ReviewGamesViewModel();
        ReviewGamesPresenter presenter = new ReviewGamesPresenter(viewModel);

        presenter.present(new ReviewGamesResponseModel("Alice", List.of(), 0, false));

        assertEquals(0, viewModel.getTotalGames());
        assertTrue(viewModel.getRows().isEmpty());
        assertEquals("No games with Elo lost found for \"Alice\".", viewModel.getMessage());
    }

    @Test
    void presentErrorUpdatesErrorMessageAndFiresErrorProperty() {
        ReviewGamesViewModel viewModel = new ReviewGamesViewModel();
        AtomicBoolean errorFired = new AtomicBoolean(false);
        viewModel.addPropertyChangeListener(evt -> {
            if (ReviewGamesViewModel.ERROR_PROPERTY.equals(evt.getPropertyName())) {
                errorFired.set(true);
            }
        });

        ReviewGamesPresenter presenter = new ReviewGamesPresenter(viewModel);
        presenter.presentError("Save failed");

        assertTrue(errorFired.get());
        assertEquals("Save failed", viewModel.getErrorMessage());
    }
}
