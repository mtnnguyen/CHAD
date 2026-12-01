package use_case;

import entity.GameSummary;
import entity.PerformanceFilter;
import entity.TimeControlFilter;

import java.util.List;

public record PerformanceRequestModel(
        List<GameSummary> games,
        String username,
        PerformanceFilter colourFilter,
        TimeControlFilter timeFilter
) {
    public PerformanceRequestModel {
        games = List.copyOf(games);
    }
}
