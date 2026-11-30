package use_case;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import entity.OpeningResult;
import entity.OpeningStatistics;

/**
 * Openings use case: map games to per-player results, group them by opening, and sort so the
 * most-played openings come first (ties broken alphabetically).
 */
public class OpeningsInteractor implements OpeningsInputBoundary {

    private final OpeningResultMapper mapper;
    private final OpeningsOutputBoundary outputBoundary;

    public OpeningsInteractor(OpeningResultMapper mapper, OpeningsOutputBoundary outputBoundary) {
        this.mapper = mapper;
        this.outputBoundary = outputBoundary;
    }

    @Override
    public void execute(OpeningsRequestModel request) {
        List<OpeningResult> results = mapper.map(request.games(), request.username());
        List<OpeningStatistics> statistics = new ArrayList<>(OpeningAnalyzer.analyze(results));
        statistics.sort(Comparator.comparingInt(OpeningStatistics::getTotalGames).reversed()
                .thenComparing(OpeningStatistics::getOpeningName));
        outputBoundary.present(new OpeningsResponseModel(statistics, results.size()));
    }
}
