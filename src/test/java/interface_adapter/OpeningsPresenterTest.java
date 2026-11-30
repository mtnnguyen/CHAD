package interface_adapter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import entity.OpeningStatistics;
import use_case.OpeningsResponseModel;

class OpeningsPresenterTest {

    private final OpeningsViewModel viewModel = new OpeningsViewModel();
    private final OpeningsPresenter presenter = new OpeningsPresenter(viewModel);

    @Test
    void formatsCountsAndWinRate() {
        presenter.present(new OpeningsResponseModel(
                List.of(new OpeningStatistics("Italian Game", 4, 1, 1)), 6));

        OpeningRow row = viewModel.getRows().get(0);
        assertEquals("Italian Game", row.opening());
        assertEquals(6, row.games());
        assertEquals(4, row.wins());
        assertEquals(1, row.draws());
        assertEquals(1, row.losses());
        assertEquals("66.7%", row.winRate());
    }

    @Test
    void smallSamplesAreLabelled() {
        presenter.present(new OpeningsResponseModel(
                List.of(new OpeningStatistics("Italian Game", 1, 0, 1),
                        new OpeningStatistics("Sicilian Defence", 4, 1, 0)), 7));

        assertEquals("Small sample", viewModel.getRows().get(0).note());
        assertEquals("", viewModel.getRows().get(1).note());
    }

    @Test
    void unknownOpeningIsLabelledHonestly() {
        presenter.present(new OpeningsResponseModel(
                List.of(new OpeningStatistics("Unknown", 10, 0, 0)), 10));

        assertEquals("No opening data in these games", viewModel.getRows().get(0).note());
    }

    @Test
    void unknownWithFewGamesGetsBothNotes() {
        presenter.present(new OpeningsResponseModel(
                List.of(new OpeningStatistics("Unknown", 1, 0, 0)), 1));

        assertEquals("No opening data in these games; Small sample", viewModel.getRows().get(0).note());
    }

    @Test
    void emptyResultGivesAHelpfulMessage() {
        presenter.present(new OpeningsResponseModel(List.of(), 0));

        assertTrue(viewModel.getRows().isEmpty());
        assertEquals("No finished games found for that username.", viewModel.getMessage());
    }

    @Test
    void viewModelNotifiesListenersEveryTime() {
        int[] notifications = {0};
        viewModel.addPropertyChangeListener(event -> notifications[0]++);

        OpeningsResponseModel same = new OpeningsResponseModel(
                List.of(new OpeningStatistics("Italian Game", 5, 0, 0)), 5);
        presenter.present(same);
        presenter.present(same);

        assertEquals(2, notifications[0]);
    }
}
