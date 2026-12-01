package interface_adapter;

import entity.GameSummary;
import entity.PerformanceFilter;
import entity.TimeControlFilter;
import use_case.PerformanceInputBoundary;
import use_case.PerformanceRequestModel;

import java.util.List;

public class PerformanceController {

    private final PerformanceInputBoundary interactor;

    public PerformanceController(PerformanceInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(
            List<GameSummary> games,
            String username,
            PerformanceFilter colourFilter,
            TimeControlFilter timeFilter
    ) {
        PerformanceRequestModel request = new PerformanceRequestModel(
                games,
                username,
                colourFilter,
                timeFilter
        );

        interactor.execute(request);
    }
}
