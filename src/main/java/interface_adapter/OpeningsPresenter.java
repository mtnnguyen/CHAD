package interface_adapter;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import entity.OpeningStatistics;
import use_case.OpeningResultMapper;
import use_case.OpeningsOutputBoundary;
import use_case.OpeningsResponseModel;

/**
 * Turns the use case's plain results into display rows: win-rate text and honest labels for
 * openings with few games or no opening data.
 */
public class OpeningsPresenter implements OpeningsOutputBoundary {

    static final String SMALL_SAMPLE_NOTE = "Small sample";
    static final String UNKNOWN_NOTE = "No opening data in these games";
    static final String EMPTY_MESSAGE = "No finished games found for that username.";

    private final OpeningsViewModel viewModel;

    public OpeningsPresenter(OpeningsViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void present(OpeningsResponseModel response) {
        if (response.openings().isEmpty()) {
            viewModel.update(List.of(), EMPTY_MESSAGE);
            return;
        }

        List<OpeningRow> rows = new ArrayList<>();
        for (OpeningStatistics opening : response.openings()) {
            rows.add(new OpeningRow(
                    opening.getOpeningName(),
                    opening.getTotalGames(),
                    opening.getWins(),
                    opening.getDraws(),
                    opening.getLosses(),
                    String.format(Locale.ROOT, "%.1f%%", opening.getWinRate()),
                    noteFor(opening)));
        }

        String summary = "Analyzed " + response.gamesAnalyzed() + " finished games. Openings with fewer than "
                + OpeningStatistics.SMALL_SAMPLE_THRESHOLD + " games are marked as small samples.";
        viewModel.update(rows, summary);
    }

    private static String noteFor(OpeningStatistics opening) {
        List<String> notes = new ArrayList<>();
        if (OpeningResultMapper.UNKNOWN.equals(opening.getOpeningName())) {
            notes.add(UNKNOWN_NOTE);
        }
        if (opening.isSmallSample()) {
            notes.add(SMALL_SAMPLE_NOTE);
        }
        return String.join("; ", notes);
    }
}
